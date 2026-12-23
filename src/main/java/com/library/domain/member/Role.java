package com.library.domain.member;

/** What a person may do in the system. Each role includes the ones before it. */
public enum Role {
    MEMBER, LIBRARIAN, ADMIN;

    public boolean includes(Role other) {
        return compareTo(other) >= 0;
    }
}
