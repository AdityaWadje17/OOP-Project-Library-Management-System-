package com.library.domain.loan;

import com.library.domain.member.Role;

public class AdminApprover extends ExtensionHandler {
    public AdminApprover(int maxDays, ExtensionHandler next) {
        super(maxDays, next);
    }

    @Override
    protected void take(ExtensionRequest request) {
        request.assignTo(Role.ADMIN);
    }
}
