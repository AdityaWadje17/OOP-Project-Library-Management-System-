package com.library.persistence.memory;

import com.library.domain.loan.ExtensionRequest;
import com.library.service.repository.ExtensionRequestRepository;

import java.util.List;

public class InMemoryExtensionRequests extends InMemoryRepository<ExtensionRequest>
        implements ExtensionRequestRepository {
    @Override
    public List<ExtensionRequest> findPending() {
        return findWhere(ExtensionRequest::isPending);
    }
}
