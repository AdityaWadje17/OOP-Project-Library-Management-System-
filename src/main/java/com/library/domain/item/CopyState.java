package com.library.domain.item;

import com.library.domain.member.Member;

import java.time.LocalDate;
import java.util.Optional;

/**
 * State pattern: every move is refused unless a state overrides it, so each
 * class lists only the moves that are legal from there.
 */
sealed interface CopyState permits Available, OnHold, Issued, Lost {

    default void issueTo(Copy copy, Member member) {
        throw refuse(copy, "issued");
    }

    default void giveBack(Copy copy, LocalDate pickupBy) {
        throw refuse(copy, "returned");
    }

    default void reportLost(Copy copy) {
        throw refuse(copy, "reported lost");
    }

    default void markFound(Copy copy, LocalDate pickupBy) {
        throw refuse(copy, "marked found");
    }

    default void releaseHold(Copy copy, LocalDate pickupBy) {
        throw refuse(copy, "released from a hold");
    }

    default Optional<Hold> hold() {
        return Optional.empty();
    }

    default String name() {
        return getClass().getSimpleName();
    }

    private IllegalCopyMoveException refuse(Copy copy, String move) {
        return new IllegalCopyMoveException(copy + " is " + name() + ", so it cannot be " + move);
    }
}
