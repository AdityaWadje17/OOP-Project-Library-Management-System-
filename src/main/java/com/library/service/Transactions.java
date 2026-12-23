package com.library.service;

import java.util.function.Supplier;

/**
 * Runs a piece of work as one step that other requests cannot interrupt.
 * In memory this is a lock. In stage 2 it becomes a database transaction.
 */
public interface Transactions {
    <T> T run(Supplier<T> work);
}
