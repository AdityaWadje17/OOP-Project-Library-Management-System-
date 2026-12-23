package com.library.domain.loan;

/**
 * Chain of Responsibility: each level deals with the requests it is allowed to
 * and passes the rest on. A request that nobody can take is refused.
 */
public abstract class ExtensionHandler {
    private final int maxDays;
    private final ExtensionHandler next;

    protected ExtensionHandler(int maxDays, ExtensionHandler next) {
        this.maxDays = maxDays;
        this.next = next;
    }

    /** Automatic first, then librarian, then admin. */
    public static ExtensionHandler chain(int automaticDays, int librarianDays, int adminDays) {
        return new AutoApprover(automaticDays,
                new LibrarianApprover(librarianDays,
                        new AdminApprover(adminDays, null)));
    }

    public final void handle(ExtensionRequest request) {
        if (accepts(request)) {
            take(request);
        } else if (next != null) {
            next.handle(request);
        } else {
            request.refuseAutomatically();
        }
    }

    protected boolean accepts(ExtensionRequest request) {
        return request.totalDays() <= maxDays;
    }

    protected abstract void take(ExtensionRequest request);
}
