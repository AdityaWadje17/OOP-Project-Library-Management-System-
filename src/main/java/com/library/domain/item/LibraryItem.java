package com.library.domain.item;

import com.library.domain.Identified;
import com.library.domain.member.BorrowingPolicy;
import com.library.domain.member.Member;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A title the library lists. The things it lends are the item's copies, and
 * the waitlist is here because a waiting member will take any copy.
 */
public abstract class LibraryItem implements CatalogNode, Identified {
    private final long id;
    private final String title;
    private final String author;
    private final BigDecimal replacementPrice;
    private final List<Copy> copies = new ArrayList<>();
    private final List<Hold> waitlist = new ArrayList<>();

    protected LibraryItem(long id, String title, String author, BigDecimal replacementPrice) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.replacementPrice = replacementPrice;
    }

    /** How long one loan lasts under this policy. Subclasses may shorten it. */
    public int loanDays(BorrowingPolicy policy) {
        return policy.loanDays();
    }

    /** Whether a late return of this item can be fined. */
    public boolean accruesFine() {
        return true;
    }

    /** Whether loans end by themselves on the due date. */
    public boolean returnsItself() {
        return false;
    }

    /** Adds a copy. If members are waiting, it is set aside for the first of them. */
    public Copy addCopy(long copyId, String barcode, LocalDate pickupBy) {
        Copy copy = new Copy(copyId, barcode, this);
        copies.add(copy);
        copy.shelve(pickupBy);
        return copy;
    }

    void joinWaitlist(Hold hold) {
        waitlist.add(hold);
    }

    /** The longest-waiting member's hold. Holds are stored in the order they were placed. */
    Optional<Hold> nextWaiting() {
        return waitlist.stream().filter(Hold::isWaiting).findFirst();
    }

    public boolean hasWaitingMembers() {
        return nextWaiting().isPresent();
    }

    /** The member's hold that is still waiting or ready for pickup, if any. */
    public Optional<Hold> activeHoldOf(Member member) {
        return waitlist.stream()
                .filter(hold -> hold.isActive() && hold.member().equals(member))
                .findFirst();
    }

    @Override
    public int countAvailable() {
        return (int) copies.stream().filter(Copy::isAvailable).count();
    }

    @Override
    public List<CatalogNode> children() {
        return List.of();
    }

    @Override
    public long id() {
        return id;
    }

    public String title() {
        return title;
    }

    public String author() {
        return author;
    }

    public BigDecimal replacementPrice() {
        return replacementPrice;
    }

    public List<Copy> copies() {
        return List.copyOf(copies);
    }

    @Override
    public String toString() {
        return title;
    }
}
