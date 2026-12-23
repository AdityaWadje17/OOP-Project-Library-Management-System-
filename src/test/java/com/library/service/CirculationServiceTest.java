package com.library.service;

import com.library.domain.RuleViolationException;
import com.library.domain.item.IllegalCopyMoveException;
import com.library.domain.item.LibraryItem;
import com.library.domain.item.NewItem;
import com.library.domain.loan.Fine;
import com.library.domain.loan.Loan;
import com.library.domain.member.Member;
import com.library.domain.member.MemberType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CirculationServiceTest extends LibraryTestBase {

    @Test
    void theDueDateComesFromTheMemberAndTheItem() {
        book("Gora", "G-1");
        LibraryItem journal = catalog.addItem(catalog.root().id(),
                NewItem.journal("Nature", "Various", new BigDecimal("400"), 12));
        catalog.addCopy(journal.id(), "J-1");
        Member premiumStudent = library.members().register("Ravi", MemberType.STUDENT, true);

        assertEquals(START.plusDays(28), desk.issue("G-1", premiumStudent.id()).dueOn());
        assertEquals(START.plusDays(7), desk.issue("J-1", premiumStudent.id()).dueOn());
    }

    @Test
    void theLoanLimitIsEnforced() {
        book("Gora", "G-1", "G-2", "G-3", "G-4");
        Member asha = standard("Asha");
        Loan first = desk.issue("G-1", asha.id());
        desk.issue("G-2", asha.id());
        desk.issue("G-3", asha.id());

        assertThrows(RuleViolationException.class, () -> desk.issue("G-4", asha.id()));

        desk.returnCopy(first.id());
        desk.issue("G-4", asha.id());
        assertEquals(3, desk.openLoans(asha.id()).size());
    }

    @Test
    void borrowingIsBlockedOnceUnpaidFinesReachTheLimit() {
        book("Gora", "G-1", "G-2");
        Member asha = standard("Asha");

        Loan loan = desk.issue("G-1", asha.id());
        clock.advanceDays(14 + 39);
        Fine first = desk.returnCopy(loan.id()).fine().orElseThrow();
        assertMoney("195", desk.unpaidFines(asha.id()));

        Loan second = desk.issue("G-1", asha.id());
        clock.advanceDays(14 + 1);
        desk.returnCopy(second.id());
        assertMoney("200", desk.unpaidFines(asha.id()));
        assertThrows(RuleViolationException.class, () -> desk.issue("G-2", asha.id()));

        desk.payFine(first.id());
        assertMoney("5", desk.unpaidFines(asha.id()));
        desk.issue("G-2", asha.id());
        assertThrows(RuleViolationException.class, () -> desk.payFine(first.id()), "paid twice");
    }

    @Test
    void aLoanCannotBeReturnedTwice() {
        book("Gora", "G-1");
        Loan loan = desk.issue("G-1", standard("Asha").id());
        desk.returnCopy(loan.id());

        assertThrows(RuleViolationException.class, () -> desk.returnCopy(loan.id()));
    }

    @Test
    void anEBookReturnsItselfOnTheDueDate() {
        LibraryItem ebook = catalog.addItem(catalog.root().id(),
                NewItem.ebook("Gitanjali", "Tagore", new BigDecimal("150"), "https://example.org/g"));
        catalog.addCopy(ebook.id(), "E-1");
        catalog.addCopy(ebook.id(), "E-2");
        book("Gora", "G-1");
        Member asha = standard("Asha");
        desk.issue("E-1", asha.id());
        desk.issue("E-2", standard("Ravi").id());
        Loan paper = desk.issue("G-1", asha.id());

        clock.advanceDays(13);
        assertTrue(desk.returnDueEBooks().isEmpty());

        clock.advanceDays(1);
        assertEquals(2, desk.returnDueEBooks().size());
        assertEquals(2, ebook.countAvailable());
        assertEquals(List.of(paper), desk.openLoans(asha.id()), "a paper book has to be brought back");
    }

    @Test
    void losingABorrowedCopyEndsTheLoanAndChargesThePrice() {
        LibraryItem book = book("Gora", "G-1");
        Member asha = standard("Asha");
        desk.issue("G-1", asha.id());

        assertMoney("600", desk.reportLost("G-1").orElseThrow().amount());

        assertTrue(desk.openLoans(asha.id()).isEmpty());
        assertEquals(0, book.countAvailable());
        assertThrows(IllegalCopyMoveException.class, () -> desk.issue("G-1", standard("Ravi").id()));
    }

    @Test
    void aCopyMissingFromTheShelfChargesNobodyAndCanBeFound() {
        LibraryItem book = book("Gora", "G-1");

        assertTrue(desk.reportLost("G-1").isEmpty());
        desk.markFound("G-1");

        assertEquals(1, book.countAvailable());
    }

    @Test
    void unknownIdsAreReportedClearly() {
        book("Gora", "G-1");

        assertThrows(NotFoundException.class, () -> desk.issue("G-1", 999));
        assertThrows(NotFoundException.class, () -> desk.issue("nope", standard("Asha").id()));
        assertThrows(NotFoundException.class, () -> desk.returnCopy(999));
        assertThrows(NotFoundException.class, () -> desk.payFine(999));
    }

    @Test
    void aBarcodeCanBeUsedOnlyOnce() {
        LibraryItem book = book("Gora", "G-1");

        assertThrows(RuleViolationException.class, () -> catalog.addCopy(book.id(), "G-1"));
        assertEquals(1, book.copies().size());
    }

    /** Many desks issue the same copy at the same moment, again and again. */
    @Test
    void simultaneousIssuesOfOneCopyProduceExactlyOneLoan() throws Exception {
        int desks = 8;
        List<Member> members = new ArrayList<>();
        for (int i = 0; i < desks; i++) {
            members.add(library.members().register("Member " + i, MemberType.STUDENT, false));
        }
        try (var threads = Executors.newFixedThreadPool(desks)) {
            for (int round = 0; round < 100; round++) {
                String barcode = "R-" + round;
                book("Round " + round, barcode);
                CyclicBarrier startTogether = new CyclicBarrier(desks);
                List<Callable<Loan>> attempts = members.stream().<Callable<Loan>>map(member -> () -> {
                    startTogether.await();
                    return desk.issue(barcode, member.id());
                }).toList();

                Loan winner = null;
                for (Future<Loan> attempt : threads.invokeAll(attempts)) {
                    try {
                        Loan loan = attempt.get();
                        assertNull(winner, "two members got " + barcode);
                        winner = loan;
                    } catch (ExecutionException refused) {
                        assertInstanceOf(IllegalCopyMoveException.class, refused.getCause());
                    }
                }
                assertNotNull(winner, "nobody got " + barcode);
                desk.returnCopy(winner.id());
            }
        }
    }
}
