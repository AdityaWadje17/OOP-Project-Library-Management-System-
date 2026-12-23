package com.library.domain.item;

import java.util.List;

/**
 * Composite pattern: one item and a whole section answer the same questions,
 * so callers never need to know which of the two they hold.
 */
public interface CatalogNode {
    int countAvailable();

    List<CatalogNode> children();
}
