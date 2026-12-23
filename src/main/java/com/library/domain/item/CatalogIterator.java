package com.library.domain.item;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Iterator pattern: visits every item below a node, depth first, without
 * exposing how sections are nested. It keeps its own stack instead of recursing.
 */
public class CatalogIterator implements Iterator<LibraryItem> {
    private final Deque<Iterator<CatalogNode>> levels = new ArrayDeque<>();
    private LibraryItem next;

    public CatalogIterator(CatalogNode root) {
        levels.push(List.of(root).iterator());
        advance();
    }

    @Override
    public boolean hasNext() {
        return next != null;
    }

    @Override
    public LibraryItem next() {
        if (next == null) {
            throw new NoSuchElementException();
        }
        LibraryItem current = next;
        advance();
        return current;
    }

    private void advance() {
        next = null;
        while (next == null && !levels.isEmpty()) {
            if (!levels.peek().hasNext()) {
                levels.pop();
                continue;
            }
            CatalogNode node = levels.peek().next();
            if (node instanceof LibraryItem item) {
                next = item;
            } else {
                levels.push(node.children().iterator());
            }
        }
    }
}
