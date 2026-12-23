package com.library.domain.member;

import java.util.Objects;

/**
 * Decorator pattern: a perk is a policy wrapped around another policy. It passes
 * every question through, and each subclass changes one answer.
 */
public abstract class PolicyPerk implements BorrowingPolicy {
    private final BorrowingPolicy inner;

    protected PolicyPerk(BorrowingPolicy inner) {
        this.inner = Objects.requireNonNull(inner, "inner");
    }

    @Override
    public int maxLoans() {
        return inner.maxLoans();
    }

    @Override
    public int loanDays() {
        return inner.loanDays();
    }
}
