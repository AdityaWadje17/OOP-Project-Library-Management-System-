package com.library.domain.member;

import com.library.domain.Identified;
import com.library.domain.RuleViolationException;

import java.math.BigDecimal;
import java.util.Objects;

/** A borrower. What they may borrow and what lateness costs are separate objects. */
public class Member implements Identified {
    private final long id;
    private final String name;
    private final MemberType type;
    private final BorrowingPolicy policy;
    private final FineStrategy fineRule;

    public Member(long id, String name, MemberType type, BorrowingPolicy policy, FineStrategy fineRule) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("A member needs a name");
        }
        this.id = id;
        this.name = name.strip();
        this.type = Objects.requireNonNull(type, "type");
        this.policy = Objects.requireNonNull(policy, "policy");
        this.fineRule = Objects.requireNonNull(fineRule, "fineRule");
    }

    /** Refuses a new loan at the loan limit, or once unpaid fines reach {@code blockedAt}. */
    public void checkCanBorrow(int openLoans, BigDecimal unpaidFines, BigDecimal blockedAt) {
        if (openLoans >= policy.maxLoans()) {
            throw new RuleViolationException(name + " already has " + openLoans + " loans, the most allowed");
        }
        if (unpaidFines.compareTo(blockedAt) >= 0) {
            throw new RuleViolationException(name + " owes ₹" + unpaidFines.toPlainString()
                    + " and must pay before borrowing");
        }
    }

    @Override
    public long id() {
        return id;
    }

    public String name() {
        return name;
    }

    public MemberType type() {
        return type;
    }

    public BorrowingPolicy policy() {
        return policy;
    }

    public FineStrategy fineRule() {
        return fineRule;
    }

    @Override
    public String toString() {
        return name;
    }
}
