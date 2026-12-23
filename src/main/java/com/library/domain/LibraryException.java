package com.library.domain;

/** Base type for every "the library does not allow that" error. */
public abstract class LibraryException extends RuntimeException {
    protected LibraryException(String message) {
        super(message);
    }
}
