package com.library.domain.item;

import com.library.domain.Identified;
import com.library.domain.RuleViolationException;
import com.library.domain.member.Member;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;

/** One member's place on an item's waitlist. */
public class Hold implements Identified {
    public enum Status {
        WAITING, READY, COLLECTED, EXPIRED, CANCELLED
    }

    private final long id;
    private final LibraryItem item;
    private final Member member;
    private final Instant placedAt;
    private Status status = Status.WAITING;
    private Copy setAside;
    private LocalDate expiresOn;

    private Hold(long id, LibraryItem item, Member member, Instant placedAt) {
        this.id = id;
        this.item = item;
        this.member = member;
        this.placedAt = placedAt;
    }

    /** Creates a hold and puts it at the end of the item's waitlist. */
    public static Hold place(long id, LibraryItem item, Member member, Instant placedAt) {
        if (item.countAvailable() > 0) {
            throw new RuleViolationException(item + " has a copy available, so there is no need to wait");
        }
        if (item.activeHoldOf(member).isPresent()) {
            throw new RuleViolationException(member + " already has a hold on " + item);
        }
        Hold hold = new Hold(id, item, member, placedAt);
        item.joinWaitlist(hold);
        return hold;
    }

    void setAside(Copy copy, LocalDate pickupBy) {
        status = Status.READY;
        setAside = copy;
        expiresOn = pickupBy;
    }

    void collect() {
        status = Status.COLLECTED;
    }

    /** The member leaves the waitlist. A copy already set aside goes to the next person. */
    public void cancel(LocalDate nextPickupBy) {
        if (!isActive()) {
            throw new RuleViolationException("This hold is already " + status.name().toLowerCase());
        }
        end(Status.CANCELLED, nextPickupBy);
    }

    /** The pickup window ended. The copy goes to the next person. */
    public void expire(LocalDate nextPickupBy) {
        if (status != Status.READY) {
            throw new RuleViolationException("Only a hold that is ready for pickup can expire");
        }
        end(Status.EXPIRED, nextPickupBy);
    }

    private void end(Status newStatus, LocalDate nextPickupBy) {
        boolean hadCopy = status == Status.READY;
        status = newStatus;
        if (hadCopy) {
            setAside.releaseHold(nextPickupBy);
        }
    }

    /** The expiry date itself is still a valid pickup day. */
    public boolean isPickupOver(LocalDate today) {
        return status == Status.READY && today.isAfter(expiresOn);
    }

    public boolean isWaiting() {
        return status == Status.WAITING;
    }

    public boolean isActive() {
        return status == Status.WAITING || status == Status.READY;
    }

    @Override
    public long id() {
        return id;
    }

    public LibraryItem item() {
        return item;
    }

    public Member member() {
        return member;
    }

    public Instant placedAt() {
        return placedAt;
    }

    public Status status() {
        return status;
    }

    /** The copy that was set aside. Empty while the member is still waiting. */
    public Optional<Copy> setAside() {
        return Optional.ofNullable(setAside);
    }

    /** The last pickup day. Empty while the member is still waiting. */
    public Optional<LocalDate> expiresOn() {
        return Optional.ofNullable(expiresOn);
    }
}
