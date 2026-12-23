package com.library.domain.member;

import java.math.BigDecimal;

/** The first few days are free, and only the days after them are charged. */
public record GracePeriodFine(int graceDays, BigDecimal perDay) implements FineStrategy {
    @Override
    public BigDecimal fineFor(long daysLate) {
        return perDay.multiply(BigDecimal.valueOf(Math.max(0, daysLate - graceDays)));
    }
}
