package com.library.domain.member;

import java.math.BigDecimal;

/** The same amount for every day late. */
public record DailyFine(BigDecimal perDay) implements FineStrategy {
    @Override
    public BigDecimal fineFor(long daysLate) {
        return perDay.multiply(BigDecimal.valueOf(Math.max(0, daysLate)));
    }
}
