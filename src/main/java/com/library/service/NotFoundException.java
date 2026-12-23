package com.library.service;

import com.library.domain.LibraryException;

public class NotFoundException extends LibraryException {
    public NotFoundException(String what, Object key) {
        super("No " + what + " found for " + key);
    }
}
