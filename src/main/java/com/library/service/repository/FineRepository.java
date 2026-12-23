package com.library.service.repository;

import com.library.domain.loan.Fine;
import com.library.domain.member.Member;

import java.util.List;

public interface FineRepository extends Repository<Fine> {
    List<Fine> findUnpaidByMember(Member member);
}
