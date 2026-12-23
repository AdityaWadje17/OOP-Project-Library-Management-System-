package com.library.domain.loan;

import com.library.domain.item.Book;
import com.library.domain.item.EBook;
import com.library.domain.item.LibraryItem;
import com.library.domain.member.BasicPolicy;
import com.library.domain.member.DailyFine;
import com.library.domain.member.FineStrategy;
import com.library.domain.member.GracePeriodFine;
import com.library.domain.member.Member;
import com.library.domain.member.MemberType;
import com.library.domain.member.NoFine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoanFineTest {
    private static final LocalDate DUE = LocalDate.of(2027, 1, 15);
    private static final BigDecimal PRICE = new BigDecimal("100");

    private final LibraryItem book = new Book(1, "Gora", "Tagore", PRICE, "0000000001");

    @ParameterizedTest(name = "{0} days after the due date costs {1}")
    @CsvSource({"-1, 0", "0, 0", "1, 5", "19, 95", "20, 100", "21, 100", "400, 100"})
    void dailyFineIsCappedAtTheReplacementPrice(int daysAfterDue, BigDecimal expected) {
        assertFine(expected, book, new DailyFine(new BigDecimal("5")), daysAfterDue);
    }

    @ParameterizedTest(name = "{0} days after the due date costs {1}")
    @CsvSource({"0, 0", "1, 0", "3, 0", "4, 2", "53, 100", "54, 100"})
    void gracePeriodFineStartsAfterTheFreeDays(int daysAfterDue, BigDecimal expected) {
        assertFine(expected, book, new GracePeriodFine(3, new BigDecimal("2")), daysAfterDue);
    }

    @Test
    void noFineIsAlwaysFree() {
        assertFine(BigDecimal.ZERO, book, new NoFine(), 400);
    }

    @Test
    void anEBookNeverEarnsAFine() {
        LibraryItem ebook = new EBook(1, "Gora", "Tagore", PRICE, "https://example.org/gora");

        assertFine(BigDecimal.ZERO, ebook, new DailyFine(new BigDecimal("5")), 10);
    }

    @Test
    void overdueStartsTheDayAfterTheDueDateAndEndsWithTheLoan() {
        Loan loan = loan(book, new NoFine());

        assertFalse(loan.isOverdue(DUE));
        assertTrue(loan.isOverdue(DUE.plusDays(1)));

        loan.close(DUE.plusDays(1));
        assertFalse(loan.isOverdue(DUE.plusDays(2)));
    }

    private static void assertFine(BigDecimal expected, LibraryItem item, FineStrategy rule, int daysAfterDue) {
        BigDecimal actual = loan(item, rule).lateFine(DUE.plusDays(daysAfterDue));
        assertEquals(0, expected.compareTo(actual), "expected " + expected + " but was " + actual);
    }

    private static Loan loan(LibraryItem item, FineStrategy rule) {
        Member member = new Member(1, "Asha", MemberType.STANDARD, new BasicPolicy(3, 14), rule);
        return new Loan(1, item.addCopy(1, "B-1", DUE), member, DUE.minusDays(14), DUE);
    }
}
