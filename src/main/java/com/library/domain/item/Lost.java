package com.library.domain.item;

import java.time.LocalDate;

/** Missing. It can only come back by being found. */
final class Lost implements CopyState {
    @Override
    public void markFound(Copy copy, LocalDate pickupBy) {
        copy.shelve(pickupBy);
    }
}
