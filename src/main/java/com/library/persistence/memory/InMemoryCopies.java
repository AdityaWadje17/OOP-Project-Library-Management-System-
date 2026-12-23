package com.library.persistence.memory;

import com.library.domain.item.Copy;
import com.library.service.repository.CopyRepository;

import java.util.Optional;

public class InMemoryCopies extends InMemoryRepository<Copy> implements CopyRepository {
    @Override
    public Optional<Copy> findByBarcode(String barcode) {
        return findWhere(copy -> copy.barcode().equals(barcode)).stream().findFirst();
    }
}
