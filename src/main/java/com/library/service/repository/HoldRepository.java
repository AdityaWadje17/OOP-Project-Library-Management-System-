package com.library.service.repository;

import com.library.domain.item.Hold;

import java.time.LocalDate;
import java.util.List;

public interface HoldRepository extends Repository<Hold> {
    List<Hold> findPickupOver(LocalDate today);
}
