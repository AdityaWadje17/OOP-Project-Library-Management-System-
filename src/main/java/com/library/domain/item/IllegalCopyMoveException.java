package com.library.domain.item;

import com.library.domain.LibraryException;

/** A move the copy's current state does not allow, such as issuing a lost copy. */
public class IllegalCopyMoveException extends LibraryException {
    public IllegalCopyMoveException(String message) {
        super(message);
    }
}
