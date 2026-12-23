package com.library.service.event;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** The observer pattern's subject. Services announce events here and never see who listens. */
public class EventPublisher {
    private static final System.Logger LOG = System.getLogger(EventPublisher.class.getName());

    private final List<LibraryEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(LibraryEventListener listener) {
        listeners.add(listener);
    }

    /** One failing listener is logged and skipped, because the change itself is already saved. */
    public void publish(LibraryEvent event) {
        for (LibraryEventListener listener : listeners) {
            try {
                listener.on(event);
            } catch (RuntimeException e) {
                LOG.log(System.Logger.Level.ERROR, "A listener failed on " + event.getClass().getSimpleName(), e);
            }
        }
    }
}
