package com.library.domain.member;

import java.math.BigDecimal;

public record NoFine() implements FineStrategy {
    @Override
    public BigDecimal fineFor(long daysLate) {
        return BigDecimal.ZERO;
    }
}
