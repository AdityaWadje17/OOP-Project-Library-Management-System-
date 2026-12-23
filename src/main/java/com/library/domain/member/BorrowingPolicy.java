package com.library.domain.member;

/** How much a member may borrow, and for how long. */
public interface BorrowingPolicy {
    int maxLoans();

    int loanDays();
}
