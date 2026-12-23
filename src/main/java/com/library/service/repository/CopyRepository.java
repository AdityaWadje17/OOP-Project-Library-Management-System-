package com.library.service.repository;

import com.library.domain.item.Copy;

import java.util.Optional;

public interface CopyRepository extends Repository<Copy> {
    Optional<Copy> findByBarcode(String barcode);
}
