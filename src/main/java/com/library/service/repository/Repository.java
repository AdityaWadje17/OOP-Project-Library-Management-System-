package com.library.service.repository;

import com.library.domain.Identified;

import java.util.List;
import java.util.Optional;

/** Storage as the services see it. They do not know whether it is memory or a database. */
public interface Repository<T extends Identified> {
    long nextId();

    T save(T entity);

    Optional<T> findById(long id);

    /** Everything stored, oldest first. */
    List<T> findAll();
}
