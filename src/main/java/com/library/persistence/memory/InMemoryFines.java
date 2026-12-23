package com.library.persistence.memory;

import com.library.domain.loan.Fine;
import com.library.domain.member.Member;
import com.library.service.repository.FineRepository;

import java.util.List;

public class InMemoryFines extends InMemoryRepository<Fine> implements FineRepository {
    @Override
    public List<Fine> findUnpaidByMember(Member member) {
        return findWhere(fine -> !fine.isPaid() && fine.loan().member().equals(member));
    }
}
