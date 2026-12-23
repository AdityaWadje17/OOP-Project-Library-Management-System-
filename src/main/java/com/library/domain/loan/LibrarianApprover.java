package com.library.domain.loan;

import com.library.domain.member.Role;

public class LibrarianApprover extends ExtensionHandler {
    public LibrarianApprover(int maxDays, ExtensionHandler next) {
        super(maxDays, next);
    }

    @Override
    protected void take(ExtensionRequest request) {
        request.assignTo(Role.LIBRARIAN);
    }
}
