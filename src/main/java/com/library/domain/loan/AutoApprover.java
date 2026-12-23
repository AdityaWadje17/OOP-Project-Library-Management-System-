package com.library.domain.loan;

/** Approves short extensions at once, unless someone is waiting for the item. */
public class AutoApprover extends ExtensionHandler {
    public AutoApprover(int maxDays, ExtensionHandler next) {
        super(maxDays, next);
    }

    @Override
    protected boolean accepts(ExtensionRequest request) {
        return super.accepts(request) && !request.someoneWaiting();
    }

    @Override
    protected void take(ExtensionRequest request) {
        request.approveAutomatically();
    }
}
