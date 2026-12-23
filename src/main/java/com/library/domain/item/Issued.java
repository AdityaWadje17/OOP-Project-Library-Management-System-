package com.library.domain.item;

import java.time.LocalDate;

/** With a member. */
final class Issued implements CopyState {
    @Override
    public void giveBack(Copy copy, LocalDate pickupBy) {
        copy.shelve(pickupBy);
    }

    @Override
    public void reportLost(Copy copy) {
        copy.become(new Lost());
    }
}
