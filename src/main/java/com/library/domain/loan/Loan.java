package com.library.domain.loan;

import com.library.domain.Identified;
import com.library.domain.RuleViolationException;
import com.library.domain.item.Copy;
import com.library.domain.item.LibraryItem;
import com.library.domain.member.Member;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/** One copy borrowed by one member. */
public class Loan implements Identified {
    private final long id;
    private final Copy copy;
    private final Member member;
    private final LocalDate issuedOn;
    private LocalDate dueOn;
    private LocalDate returnedOn;
    private int extendedDays;

    public Loan(long id, Copy copy, Member member, LocalDate issuedOn, LocalDate dueOn) {
        this.id = id;
        this.copy = copy;
        this.member = member;
        this.issuedOn = issuedOn;
        this.dueOn = dueOn;
    }

    /** Worked out from the dates, never stored, so it cannot go stale. */
    public boolean isOverdue(LocalDate today) {
        return isOpen() && today.isAfter(dueOn);
    }

    public void close(LocalDate today) {
        requireOpen();
        returnedOn = today;
    }

    public void extend(int days) {
        requireOpen();
        dueOn = dueOn.plusDays(days);
        extendedDays += days;
    }

    /** What a return on this day costs. It is never more than the item's replacement price. */
    public BigDecimal lateFine(LocalDate returnDay) {
        long daysLate = ChronoUnit.DAYS.between(dueOn, returnDay);
        if (daysLate <= 0 || !item().accruesFine()) {
            return BigDecimal.ZERO;
        }
        return member.fineRule().fineFor(daysLate).min(item().replacementPrice());
    }

    public void requireOpen() {
        if (!isOpen()) {
            throw new RuleViolationException("The loan of " + copy + " ended on " + returnedOn);
        }
    }

    public boolean isOpen() {
        return returnedOn == null;
    }

    @Override
    public long id() {
        return id;
    }

    public Copy copy() {
        return copy;
    }

    public LibraryItem item() {
        return copy.item();
    }

    public Member member() {
        return member;
    }

    public LocalDate issuedOn() {
        return issuedOn;
    }

    public LocalDate dueOn() {
        return dueOn;
    }

    /** The day the loan ended. Empty while it is open. */
    public Optional<LocalDate> returnedOn() {
        return Optional.ofNullable(returnedOn);
    }

    /** Days added so far by all approved extensions together. */
    public int extendedDays() {
        return extendedDays;
    }
}
