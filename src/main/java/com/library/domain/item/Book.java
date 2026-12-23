package com.library.domain.item;

import java.math.BigDecimal;

public class Book extends LibraryItem {
    private final String isbn;

    public Book(long id, String title, String author, BigDecimal replacementPrice, String isbn) {
        super(id, title, author, replacementPrice);
        this.isbn = isbn;
    }

    public String isbn() {
        return isbn;
    }
}
