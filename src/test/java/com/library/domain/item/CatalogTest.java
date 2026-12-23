package com.library.domain.item;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The Composite, Iterator and Builder parts of the catalog. */
class CatalogTest {
    private static final BigDecimal PRICE = new BigDecimal("300");
    private static final LocalDate PICKUP_BY = LocalDate.of(2027, 1, 7);

    private final Section root = new Section(1, "Library");
    private final Section fiction = new Section(2, "Fiction");
    private final Section poetry = new Section(3, "Poetry");
    private final Section empty = new Section(4, "Empty");
    private final Book guide = new Book(1, "Library Guide", "Staff", PRICE, "0000000001");
    private final Book novel = new Book(2, "Gora", "Rabindranath Tagore", PRICE, "0000000002");
    private final Book poems = new Book(3, "Gitanjali", "Rabindranath Tagore", PRICE, "0000000003");

    @BeforeEach
    void buildTree() {
        root.add(guide);
        root.add(empty);
        root.add(fiction);
        fiction.add(poetry);
        poetry.add(poems);
        fiction.add(novel);
        novel.addCopy(1, "N-1", PICKUP_BY);
        novel.addCopy(2, "N-2", PICKUP_BY);
        poems.addCopy(3, "P-1", PICKUP_BY);
    }

    @Test
    void countingWorksTheSameOnAnItemAndASection() {
        assertEquals(2, novel.countAvailable());
        assertEquals(1, poetry.countAvailable());
        assertEquals(3, root.countAvailable());
        assertEquals(0, empty.countAvailable());
    }

    @Test
    void aLostCopyIsNotCounted() {
        novel.copies().getFirst().reportLost();

        assertEquals(1, novel.countAvailable());
        assertEquals(2, root.countAvailable());
    }

    @Test
    void theIteratorVisitsEveryItemDepthFirst() {
        List<LibraryItem> visited = new ArrayList<>();
        new CatalogIterator(root).forEachRemaining(visited::add);

        assertEquals(List.of(guide, poems, novel), visited);
    }

    @Test
    void theIteratorEndsCleanly() {
        CatalogIterator nothing = new CatalogIterator(empty);

        assertFalse(nothing.hasNext());
        assertThrows(NoSuchElementException.class, nothing::next);
    }

    @Test
    void aSectionCannotContainItself() {
        assertThrows(IllegalArgumentException.class, () -> root.add(root));
        assertThrows(IllegalArgumentException.class, () -> poetry.add(root));
        assertThrows(IllegalArgumentException.class, () -> fiction.add(novel), "added twice");
    }

    @Test
    void searchFiltersAreOptionalAndIgnoreCase() {
        assertTrue(SearchQuery.builder().build().matches(guide));
        assertTrue(SearchQuery.builder().author("TAGORE").title("gita").build().matches(poems));
        assertFalse(SearchQuery.builder().author("tagore").title("gita").build().matches(novel));
        assertFalse(SearchQuery.builder().availableOnly().build().matches(guide), "it has no copies");
    }
}
