package com.library.domain.member;

/** Perk: more loans at the same time. */
public class ExtraLoans extends PolicyPerk {
    private final int extra;

    public ExtraLoans(BorrowingPolicy inner, int extra) {
        super(inner);
        this.extra = extra;
    }

    @Override
    public int maxLoans() {
        return super.maxLoans() + extra;
    }
}
