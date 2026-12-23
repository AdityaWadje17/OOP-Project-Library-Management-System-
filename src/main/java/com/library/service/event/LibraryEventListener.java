package com.library.service.event;

/** Observer pattern: anything that wants to react to library events. */
@FunctionalInterface
public interface LibraryEventListener {
    void on(LibraryEvent event);
}
