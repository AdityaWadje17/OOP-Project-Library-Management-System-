package com.library.domain.member;

/** Perk: more days for each loan. */
public class LongerLoans extends PolicyPerk {
    private final int extraDays;

    public LongerLoans(BorrowingPolicy inner, int extraDays) {
        super(inner);
        this.extraDays = extraDays;
    }

    @Override
    public int loanDays() {
        return super.loanDays() + extraDays;
    }
}
