package com.library.domain.member;

import java.math.BigDecimal;

/** Strategy pattern: one interchangeable rule for what lateness costs. */
@FunctionalInterface
public interface FineStrategy {
    BigDecimal fineFor(long daysLate);
}
