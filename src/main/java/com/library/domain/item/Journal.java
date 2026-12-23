package com.library.domain.item;

import com.library.domain.member.BorrowingPolicy;

import java.math.BigDecimal;

/** Journals go out for a short time only, whatever the member's policy allows. */
public class Journal extends LibraryItem {
    private final int issueNo;
    private final int maxLoanDays;

    public Journal(long id, String title, String author, BigDecimal replacementPrice,
                   int issueNo, int maxLoanDays) {
        super(id, title, author, replacementPrice);
        this.issueNo = issueNo;
        this.maxLoanDays = maxLoanDays;
    }

    @Override
    public int loanDays(BorrowingPolicy policy) {
        return Math.min(maxLoanDays, super.loanDays(policy));
    }

    public int issueNo() {
        return issueNo;
    }
}
