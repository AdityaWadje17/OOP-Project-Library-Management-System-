package com.library.service;

import com.library.Library;
import com.library.demo.AdjustableClock;
import com.library.domain.item.LibraryItem;
import com.library.domain.item.NewItem;
import com.library.domain.member.Member;
import com.library.domain.member.MemberType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** A fresh library with the real rules, a clock the test controls, and recorded messages. */
abstract class LibraryTestBase {
    static final LocalDate START = LocalDate.of(2027, 1, 4);

    final AdjustableClock clock = new AdjustableClock(START);
    final List<String> messages = new ArrayList<>();
    final Library library = Library.inMemory(LibraryRules.load(), clock,
            (member, text) -> messages.add(member + ": " + text));

    final CatalogService catalog = library.catalog();
    final CirculationService desk = library.circulation();
    final HoldService holds = library.holds();
    final ExtensionService extensions = library.extensions();

    /** A ₹600 book with the given copies. */
    LibraryItem book(String title, String... barcodes) {
        LibraryItem item = catalog.addItem(catalog.root().id(),
                NewItem.book(title, "Author", new BigDecimal("600"), "9780132350884"));
        for (String barcode : barcodes) {
            catalog.addCopy(item.id(), barcode);
        }
        return item;
    }

    Member standard(String name) {
        return library.members().register(name, MemberType.STANDARD, false);
    }

    LocalDate today() {
        return LocalDate.now(clock);
    }

    static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "expected " + expected + " but was " + actual);
    }
}
