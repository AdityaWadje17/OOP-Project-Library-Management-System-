package com.library.persistence.memory;

import com.library.service.Transactions;

import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;

/**
 * One lock for the whole library, so two requests never change it at the same moment.
 * It cannot undo a half-finished step, so services check everything before they change anything.
 */
public class LockTransactions implements Transactions {
    private final ReentrantLock lock = new ReentrantLock();

    @Override
    public <T> T run(Supplier<T> work) {
        lock.lock();
        try {
            return work.get();
        } finally {
            lock.unlock();
        }
    }
}
