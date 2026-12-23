package com.library.persistence.memory;

import com.library.domain.item.Copy;
import com.library.domain.loan.Loan;
import com.library.domain.member.Member;
import com.library.service.repository.LoanRepository;

import java.util.List;
import java.util.Optional;

public class InMemoryLoans extends InMemoryRepository<Loan> implements LoanRepository {
    @Override
    public List<Loan> findOpen() {
        return findWhere(Loan::isOpen);
    }

    @Override
    public List<Loan> findOpenByMember(Member member) {
        return findWhere(loan -> loan.isOpen() && loan.member().equals(member));
    }

    @Override
    public Optional<Loan> findOpenByCopy(Copy copy) {
        return findWhere(loan -> loan.isOpen() && loan.copy().equals(copy)).stream().findFirst();
    }
}
