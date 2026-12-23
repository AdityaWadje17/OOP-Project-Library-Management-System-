package com.library.service.repository;

import com.library.domain.loan.ExtensionRequest;

import java.util.List;

public interface ExtensionRequestRepository extends Repository<ExtensionRequest> {
    List<ExtensionRequest> findPending();
}
