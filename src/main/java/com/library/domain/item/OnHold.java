package com.library.domain.item;

import com.library.domain.member.Member;

import java.time.LocalDate;
import java.util.Optional;

/** Set aside for one member, who is the only person it can be issued to. */
final class OnHold implements CopyState {
    private final Hold hold;

    OnHold(Hold hold) {
        this.hold = hold;
    }

    @Override
    public void issueTo(Copy copy, Member member) {
        if (!hold.member().equals(member)) {
            throw new IllegalCopyMoveException(copy + " is set aside for another member");
        }
        hold.collect();
        copy.become(new Issued());
    }

    @Override
    public void releaseHold(Copy copy, LocalDate pickupBy) {
        copy.shelve(pickupBy);
    }

    @Override
    public Optional<Hold> hold() {
        return Optional.of(hold);
    }
}
