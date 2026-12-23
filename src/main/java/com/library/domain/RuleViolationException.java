package com.library.domain;

/** A request that is well formed but breaks a library rule, such as the loan limit. */
public class RuleViolationException extends LibraryException {
    public RuleViolationException(String message) {
        super(message);
    }
}
