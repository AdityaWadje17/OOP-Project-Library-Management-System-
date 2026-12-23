package com.library.service;

import com.library.domain.RuleViolationException;
import com.library.domain.item.Copy;
import com.library.domain.item.Hold;
import com.library.domain.item.IllegalCopyMoveException;
import com.library.domain.item.LibraryItem;
import com.library.domain.loan.Loan;
import com.library.domain.member.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HoldServiceTest extends LibraryTestBase {
    private final Member asha = standard("Asha");
    private final Member ravi = standard("Ravi");
    private final Member meera = standard("Meera");
    private final Member kabir = standard("Kabir");
    private LibraryItem book;
    private Copy copy;
    private Loan ashaLoan;

    @BeforeEach
    void ashaHasTheOnlyCopy() {
        book = book("Gora", "G-1");
        copy = book.copies().getFirst();
        ashaLoan = desk.issue("G-1", asha.id());
    }

    @Test
    void threeWaitingMembersGetTheCopyInTheOrderTheyAsked() {
        List<Member> queue = List.of(ravi, meera, kabir);
        queue.forEach(member -> holds.place(book.id(), member.id()));

        Loan current = ashaLoan;
        for (Member next : queue) {
            desk.returnCopy(current.id());
            assertSame(next, copy.hold().orElseThrow().member());
            current = desk.issue("G-1", next.id());
        }
        desk.returnCopy(current.id());
        assertTrue(copy.isAvailable());
    }

    @Test
    void anExpiredPickupPassesToTheNextPerson() {
        Hold first = holds.place(book.id(), ravi.id());
        Hold second = holds.place(book.id(), meera.id());
        desk.returnCopy(ashaLoan.id());

        clock.advanceDays(3);
        assertTrue(holds.expirePickups().isEmpty(), "the third day is still a pickup day");

        clock.advanceDays(1);
        assertEquals(List.of(first), holds.expirePickups());
        assertEquals(Hold.Status.EXPIRED, first.status());
        assertEquals(Hold.Status.READY, second.status());
        assertEquals(today().plusDays(3), second.expiresOn().orElseThrow());
        assertTrue(messages.getLast().startsWith("Meera: Gora is ready"));
        assertThrows(IllegalCopyMoveException.class, () -> desk.issue("G-1", ravi.id()));
    }

    @Test
    void anExpiredPickupWithNobodyElseWaitingGoesToTheShelf() {
        holds.place(book.id(), ravi.id());
        desk.returnCopy(ashaLoan.id());

        clock.advanceDays(4);
        holds.expirePickups();

        assertTrue(copy.isAvailable());
    }

    @Test
    void cancellingAReadyHoldPassesTheCopyOn() {
        Hold first = holds.place(book.id(), ravi.id());
        Hold second = holds.place(book.id(), meera.id());
        desk.returnCopy(ashaLoan.id());

        holds.cancel(first.id());

        assertSame(second, copy.hold().orElseThrow());
        assertTrue(messages.getLast().startsWith("Meera: Gora is ready"));
        assertThrows(RuleViolationException.class, () -> holds.cancel(first.id()), "cancelled twice");
    }

    @Test
    void cancellingAWaitingHoldSkipsThatMember() {
        Hold first = holds.place(book.id(), ravi.id());
        holds.place(book.id(), meera.id());

        holds.cancel(first.id());
        desk.returnCopy(ashaLoan.id());

        assertSame(meera, copy.hold().orElseThrow().member());
    }

    @Test
    void aHoldNeedsAReasonToWait() {
        LibraryItem onShelf = book("Gitanjali", "T-1");
        assertThrows(RuleViolationException.class, () -> holds.place(onShelf.id(), ravi.id()));

        holds.place(book.id(), ravi.id());
        assertThrows(RuleViolationException.class, () -> holds.place(book.id(), ravi.id()), "two holds");
    }

    @Test
    void theDeskIssuesTheCopyThatWasSetAside() {
        holds.place(book.id(), ravi.id());
        desk.returnCopy(ashaLoan.id());
        catalog.addCopy(book.id(), "G-2");

        assertThrows(RuleViolationException.class, () -> desk.issue("G-2", ravi.id()));
        desk.issue("G-1", ravi.id());
        assertEquals(1, book.countAvailable());
    }

    @Test
    void newAndFoundCopiesGoToTheWaitlistFirst() {
        holds.place(book.id(), ravi.id());
        holds.place(book.id(), meera.id());
        desk.reportLost("G-1");

        Copy second = catalog.addCopy(book.id(), "G-2");
        desk.markFound("G-1");

        assertSame(ravi, second.hold().orElseThrow().member());
        assertSame(meera, copy.hold().orElseThrow().member());
        assertEquals(0, book.countAvailable());
    }
}
