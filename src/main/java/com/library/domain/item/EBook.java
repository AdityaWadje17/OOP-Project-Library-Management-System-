package com.library.domain.item;

import java.math.BigDecimal;

/** Each copy is one licence. A loan ends by itself on the due date, so it is never late. */
public class EBook extends LibraryItem {
    private final String accessUrl;

    public EBook(long id, String title, String author, BigDecimal replacementPrice, String accessUrl) {
        super(id, title, author, replacementPrice);
        this.accessUrl = accessUrl;
    }

    @Override
    public boolean accruesFine() {
        return false;
    }

    @Override
    public boolean returnsItself() {
        return true;
    }

    public String accessUrl() {
        return accessUrl;
    }
}
