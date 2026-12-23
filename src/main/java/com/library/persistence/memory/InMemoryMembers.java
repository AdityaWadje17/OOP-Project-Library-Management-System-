package com.library.persistence.memory;

import com.library.domain.member.Member;
import com.library.service.repository.MemberRepository;

public class InMemoryMembers extends InMemoryRepository<Member> implements MemberRepository {
}
