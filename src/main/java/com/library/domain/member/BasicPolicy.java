package com.library.domain.member;

/** The plain policy for a member type, before any perks. */
public record BasicPolicy(int maxLoans, int loanDays) implements BorrowingPolicy {
    public BasicPolicy {
        if (maxLoans < 1 || loanDays < 1) {
            throw new IllegalArgumentException("A policy needs at least one loan and one day");
        }
    }
}
