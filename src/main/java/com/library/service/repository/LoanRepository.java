package com.library.service.repository;

import com.library.domain.item.Copy;
import com.library.domain.loan.Loan;
import com.library.domain.member.Member;

import java.util.List;
import java.util.Optional;

public interface LoanRepository extends Repository<Loan> {
    List<Loan> findOpen();

    List<Loan> findOpenByMember(Member member);

    Optional<Loan> findOpenByCopy(Copy copy);
}
