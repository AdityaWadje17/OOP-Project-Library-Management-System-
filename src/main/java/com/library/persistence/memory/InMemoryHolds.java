package com.library.persistence.memory;

import com.library.domain.item.Hold;
import com.library.service.repository.HoldRepository;

import java.time.LocalDate;
import java.util.List;

public class InMemoryHolds extends InMemoryRepository<Hold> implements HoldRepository {
    @Override
    public List<Hold> findPickupOver(LocalDate today) {
        return findWhere(hold -> hold.isPickupOver(today));
    }
}
