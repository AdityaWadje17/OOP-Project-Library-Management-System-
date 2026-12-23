package com.library.persistence.memory;

import com.library.domain.Identified;
import com.library.service.repository.Repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Predicate;

/** Shared storage code. The map is sorted by id, so lists come back oldest first. */
abstract class InMemoryRepository<T extends Identified> implements Repository<T> {
    private final Map<Long, T> stored = new ConcurrentSkipListMap<>();
    private final AtomicLong lastId = new AtomicLong();

    @Override
    public long nextId() {
        return lastId.incrementAndGet();
    }

    @Override
    public T save(T entity) {
        stored.put(entity.id(), entity);
        return entity;
    }

    @Override
    public Optional<T> findById(long id) {
        return Optional.ofNullable(stored.get(id));
    }

    @Override
    public List<T> findAll() {
        return List.copyOf(stored.values());
    }

    protected List<T> findWhere(Predicate<T> condition) {
        return stored.values().stream().filter(condition).toList();
    }
}
