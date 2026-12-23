package com.library.domain.item;

import java.math.BigDecimal;

/** Simple Factory: the one place that checks a request and picks the class to create. */
public class ItemFactory {
    private final int journalMaxLoanDays;

    public ItemFactory(int journalMaxLoanDays) {
        this.journalMaxLoanDays = journalMaxLoanDays;
    }

    public LibraryItem create(long id, NewItem request) {
        require(request.type() != null, "Choose an item type");
        String title = text(request.title(), "title");
        String author = text(request.author(), "author");
        BigDecimal price = request.replacementPrice();
        require(price != null && price.signum() >= 0, "The replacement price must be zero or more");

        return switch (request.type()) {
            case BOOK -> new Book(id, title, author, price, isbn(request.isbn()));
            case EBOOK -> new EBook(id, title, author, price, url(request.accessUrl()));
            case JOURNAL -> new Journal(id, title, author, price, issueNo(request.issueNo()), journalMaxLoanDays);
        };
    }

    private static String isbn(String value) {
        String digits = text(value, "ISBN").replaceAll("[- ]", "");
        require(digits.matches("\\d{9}[\\dX]|\\d{13}"), "An ISBN has 10 or 13 digits");
        return digits;
    }

    private static String url(String value) {
        String url = text(value, "access URL");
        require(url.matches("https?://\\S+"), "The access URL must start with http:// or https://");
        return url;
    }

    private static int issueNo(Integer value) {
        require(value != null && value > 0, "The issue number must be 1 or more");
        return value;
    }

    private static String text(String value, String field) {
        require(value != null && !value.isBlank(), "The " + field + " is missing");
        return value.strip();
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }
}
