package com.library.domain.loan;

import com.library.domain.Identified;
import com.library.domain.RuleViolationException;
import com.library.domain.member.Role;

import java.util.Optional;

/** A member asking for more time on a loan. */
public class ExtensionRequest implements Identified {
    public enum Status {
        PENDING, APPROVED, REFUSED
    }

    /** Recorded as the decider when no person was involved. */
    public static final String SYSTEM = "system";

    private final long id;
    private final Loan loan;
    private final int days;
    private final boolean someoneWaiting;
    private Status status = Status.PENDING;
    private Role neededRole;
    private String decidedBy;

    public ExtensionRequest(long id, Loan loan, int days) {
        if (days < 1) {
            throw new IllegalArgumentException("Ask for at least one day");
        }
        this.id = id;
        this.loan = loan;
        this.days = days;
        this.someoneWaiting = loan.item().hasWaitingMembers();
    }

    /**
     * Days extended in total if this is approved. Approval limits apply to the total,
     * so many short requests cannot get around the limit on one long request.
     */
    public int totalDays() {
        // Widened first: a huge request must not overflow into a small number.
        return (int) Math.min(Integer.MAX_VALUE, (long) loan.extendedDays() + days);
    }

    void assignTo(Role role) {
        neededRole = role;
    }

    void approveAutomatically() {
        approve(SYSTEM);
    }

    void refuseAutomatically() {
        refuse(SYSTEM);
    }

    /** A person decides. Their role must be at least the one the request was sent to. */
    public void decide(boolean approve, Role role, String decider) {
        if (decider == null || decider.isBlank()) {
            throw new IllegalArgumentException("Record who made the decision");
        }
        if (neededRole == null || !role.includes(neededRole)) {
            throw new RuleViolationException("A " + role.name().toLowerCase() + " cannot decide this request");
        }
        if (approve) {
            approve(decider);
        } else {
            refuse(decider);
        }
    }

    private void approve(String decider) {
        requirePending();
        loan.extend(days);
        status = Status.APPROVED;
        decidedBy = decider;
    }

    private void refuse(String decider) {
        requirePending();
        status = Status.REFUSED;
        decidedBy = decider;
    }

    private void requirePending() {
        if (status != Status.PENDING) {
            throw new RuleViolationException("This request was already " + status.name().toLowerCase());
        }
    }

    /** Still needs an answer. A request whose loan has ended no longer does. */
    public boolean isPending() {
        return status == Status.PENDING && loan.isOpen();
    }

    @Override
    public long id() {
        return id;
    }

    public Loan loan() {
        return loan;
    }

    public int days() {
        return days;
    }

    public boolean someoneWaiting() {
        return someoneWaiting;
    }

    public Status status() {
        return status;
    }

    /** Who must decide. Empty if the system decided by itself. */
    public Optional<Role> neededRole() {
        return Optional.ofNullable(neededRole);
    }

    public Optional<String> decidedBy() {
        return Optional.ofNullable(decidedBy);
    }
}
