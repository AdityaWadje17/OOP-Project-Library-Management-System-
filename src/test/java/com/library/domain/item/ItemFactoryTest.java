package com.library.domain.item;

import com.library.domain.member.BasicPolicy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ItemFactoryTest {
    private static final BigDecimal PRICE = new BigDecimal("300");

    private final ItemFactory factory = new ItemFactory(7);

    @Test
    void createsTheClassForEachType() {
        Book book = assertInstanceOf(Book.class,
                factory.create(1, NewItem.book("Clean Code", "Martin", PRICE, "978-0-13-235088-4")));
        assertEquals("9780132350884", book.isbn());

        LibraryItem ebook = factory.create(2, NewItem.ebook("Gora", "Tagore", PRICE, "https://example.org/gora"));
        assertInstanceOf(EBook.class, ebook);
        assertFalse(ebook.accruesFine());

        assertInstanceOf(Journal.class, factory.create(3, NewItem.journal("Nature", "Various", PRICE, 12)));
    }

    @Test
    void aJournalIsCappedButNeverLengthensAShortLoan() {
        LibraryItem journal = factory.create(1, NewItem.journal("Nature", "Various", PRICE, 12));

        assertEquals(7, journal.loanDays(new BasicPolicy(3, 14)));
        assertEquals(5, journal.loanDays(new BasicPolicy(3, 5)));
    }

    @ParameterizedTest
    @MethodSource("badRequests")
    void refusesBadRequests(NewItem request) {
        assertThrows(IllegalArgumentException.class, () -> factory.create(1, request));
    }

    static Stream<NewItem> badRequests() {
        return Stream.of(
                NewItem.book(" ", "Martin", PRICE, "9780132350884"),
                NewItem.book("Clean Code", null, PRICE, "9780132350884"),
                NewItem.book("Clean Code", "Martin", new BigDecimal("-1"), "9780132350884"),
                NewItem.book("Clean Code", "Martin", null, "9780132350884"),
                NewItem.book("Clean Code", "Martin", PRICE, "12345"),
                NewItem.ebook("Gora", "Tagore", PRICE, "not a link"),
                NewItem.journal("Nature", "Various", PRICE, 0),
                new NewItem(null, "Gora", "Tagore", PRICE, null, null, null));
    }
}
