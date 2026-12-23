package com.library.domain.item;

import java.util.Locale;

/** Builder pattern: every filter is optional, and a query with none matches everything. */
public final class SearchQuery {
    private final String title;
    private final String author;
    private final boolean availableOnly;

    private SearchQuery(Builder builder) {
        this.title = builder.title;
        this.author = builder.author;
        this.availableOnly = builder.availableOnly;
    }

    public static Builder builder() {
        return new Builder();
    }

    public boolean matches(LibraryItem item) {
        return contains(item.title(), title)
                && contains(item.author(), author)
                && (!availableOnly || item.countAvailable() > 0);
    }

    private static boolean contains(String text, String wanted) {
        return text.toLowerCase(Locale.ROOT).contains(wanted);
    }

    public static final class Builder {
        private String title = "";
        private String author = "";
        private boolean availableOnly;

        private Builder() {
        }

        public Builder title(String title) {
            this.title = normalise(title);
            return this;
        }

        public Builder author(String author) {
            this.author = normalise(author);
            return this;
        }

        public Builder availableOnly() {
            this.availableOnly = true;
            return this;
        }

        public SearchQuery build() {
            return new SearchQuery(this);
        }

        private static String normalise(String text) {
            return text == null ? "" : text.strip().toLowerCase(Locale.ROOT);
        }
    }
}
