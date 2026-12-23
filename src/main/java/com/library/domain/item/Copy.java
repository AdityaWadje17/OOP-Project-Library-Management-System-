package com.library.domain.item;

import com.library.domain.Identified;
import com.library.domain.member.Member;

import java.time.LocalDate;
import java.util.Optional;

/**
 * One physical volume, or one e-book licence. Each move is passed to the current
 * {@link CopyState}, which either performs it or refuses it.
 */
public class Copy implements Identified {
    private final long id;
    private final String barcode;
    private final LibraryItem item;
    private CopyState state = new Available();

    Copy(long id, String barcode, LibraryItem item) {
        if (barcode == null || barcode.isBlank()) {
            throw new IllegalArgumentException("A copy needs a barcode");
        }
        this.id = id;
        this.barcode = barcode;
        this.item = item;
    }

    public void issueTo(Member member) {
        state.issueTo(this, member);
    }

    /** @param pickupBy the last pickup day, used if the copy goes to a waiting member */
    public void giveBack(LocalDate pickupBy) {
        state.giveBack(this, pickupBy);
    }

    public void reportLost() {
        state.reportLost(this);
    }

    public void markFound(LocalDate pickupBy) {
        state.markFound(this, pickupBy);
    }

    /** Called by {@link Hold} when a set-aside copy is no longer wanted. */
    void releaseHold(LocalDate pickupBy) {
        state.releaseHold(this, pickupBy);
    }

    /**
     * The only route back to Available. Checking the waitlist here means no
     * caller can put a copy on the shelf while somebody is waiting for it.
     */
    void shelve(LocalDate pickupBy) {
        Optional<Hold> next = item.nextWaiting();
        if (next.isPresent()) {
            next.get().setAside(this, pickupBy);
            become(new OnHold(next.get()));
        } else {
            become(new Available());
        }
    }

    void become(CopyState newState) {
        state = newState;
    }

    public boolean isAvailable() {
        return state instanceof Available;
    }

    /** The hold this copy is set aside for, if any. */
    public Optional<Hold> hold() {
        return state.hold();
    }

    public String stateName() {
        return state.name();
    }

    @Override
    public long id() {
        return id;
    }

    public String barcode() {
        return barcode;
    }

    public LibraryItem item() {
        return item;
    }

    @Override
    public String toString() {
        return item.title() + " [" + barcode + "]";
    }
}
