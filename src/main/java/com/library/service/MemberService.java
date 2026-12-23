package com.library.service;

import com.library.domain.member.Member;
import com.library.domain.member.MemberType;
import com.library.service.repository.MemberRepository;

/** Registers members with the policy and fine rule their type gives them. */
public class MemberService {
    private final MemberRepository members;
    private final LibraryRules rules;
    private final Transactions transactions;

    public MemberService(MemberRepository members, LibraryRules rules, Transactions transactions) {
        this.members = members;
        this.rules = rules;
        this.transactions = transactions;
    }

    public Member register(String name, MemberType type, boolean premium) {
        if (type == null) {
            throw new IllegalArgumentException("Choose a member type");
        }
        return transactions.run(() -> members.save(new Member(members.nextId(), name, type,
                rules.policyFor(type, premium), rules.fineRuleFor(type))));
    }
}
