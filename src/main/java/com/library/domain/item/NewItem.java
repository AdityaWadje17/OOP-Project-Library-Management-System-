package com.library.domain.item;

import java.math.BigDecimal;

/**
 * A request to add an item, as it might arrive from a form. Only the field that
 * belongs to the type is used: isbn, accessUrl or issueNo.
 */
public record NewItem(ItemType type, String title, String author, BigDecimal replacementPrice,
                      String isbn, String accessUrl, Integer issueNo) {

    public static NewItem book(String title, String author, BigDecimal price, String isbn) {
        return new NewItem(ItemType.BOOK, title, author, price, isbn, null, null);
    }

    public static NewItem ebook(String title, String author, BigDecimal price, String accessUrl) {
        return new NewItem(ItemType.EBOOK, title, author, price, null, accessUrl, null);
    }

    public static NewItem journal(String title, String author, BigDecimal price, int issueNo) {
        return new NewItem(ItemType.JOURNAL, title, author, price, null, null, issueNo);
    }
}
