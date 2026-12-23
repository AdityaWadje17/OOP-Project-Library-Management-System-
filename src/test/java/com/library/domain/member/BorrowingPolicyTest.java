package com.library.domain.member;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BorrowingPolicyTest {
    private final BorrowingPolicy basic = new BasicPolicy(3, 14);

    @Test
    void perksAddUpInAnyOrder() {
        for (BorrowingPolicy premium : new BorrowingPolicy[] {
                new LongerLoans(new ExtraLoans(basic, 2), 7),
                new ExtraLoans(new LongerLoans(basic, 7), 2)}) {
            assertEquals(5, premium.maxLoans());
            assertEquals(21, premium.loanDays());
        }
    }

    @Test
    void theSamePerkCanBeStackedTwice() {
        assertEquals(6, new ExtraLoans(new ExtraLoans(basic, 2), 1).maxLoans());
    }
}
