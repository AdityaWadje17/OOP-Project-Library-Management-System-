package com.library.service.event;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Keeps a dated line for every event. */
public class AuditLog implements LibraryEventListener {
    public record Entry(Instant happenedAt, String event, String details) {
    }

    private final Clock clock;
    private final List<Entry> entries = new CopyOnWriteArrayList<>();

    public AuditLog(Clock clock) {
        this.clock = clock;
    }

    @Override
    public void on(LibraryEvent event) {
        entries.add(new Entry(clock.instant(), event.getClass().getSimpleName(), event.details()));
    }

    public List<Entry> entries() {
        return List.copyOf(entries);
    }
}
