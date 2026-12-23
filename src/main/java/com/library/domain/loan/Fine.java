package com.library.domain.loan;

import com.library.domain.Identified;
import com.library.domain.RuleViolationException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

/** Money owed for one loan. */
public class Fine implements Identified {
    private final long id;
    private final Loan loan;
    private final BigDecimal amount;
    private LocalDate paidOn;

    public Fine(long id, Loan loan, BigDecimal amount) {
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("A fine must be more than zero");
        }
        this.id = id;
        this.loan = loan;
        this.amount = amount;
    }

    public void markPaid(LocalDate today) {
        if (isPaid()) {
            throw new RuleViolationException("This fine was already paid on " + paidOn);
        }
        paidOn = today;
    }

    public boolean isPaid() {
        return paidOn != null;
    }

    @Override
    public long id() {
        return id;
    }

    public Loan loan() {
        return loan;
    }

    public BigDecimal amount() {
        return amount;
    }

    public Optional<LocalDate> paidOn() {
        return Optional.ofNullable(paidOn);
    }
}
