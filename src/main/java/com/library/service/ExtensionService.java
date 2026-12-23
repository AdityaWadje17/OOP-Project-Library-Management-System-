package com.library.service;

import com.library.domain.RuleViolationException;
import com.library.domain.loan.ExtensionHandler;
import com.library.domain.loan.ExtensionRequest;
import com.library.domain.loan.Loan;
import com.library.domain.member.Role;
import com.library.service.event.EventPublisher;
import com.library.service.event.LibraryEvent.ExtensionDecided;
import com.library.service.repository.ExtensionRequestRepository;
import com.library.service.repository.LoanRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

/** Requests for more time, and the decisions on them. */
public class ExtensionService {
    private final ExtensionRequestRepository requests;
    private final LoanRepository loans;
    private final ExtensionHandler approvers;
    private final EventPublisher events;
    private final Transactions transactions;
    private final Clock clock;

    public ExtensionService(ExtensionRequestRepository requests, LoanRepository loans, ExtensionHandler approvers,
                            EventPublisher events, Transactions transactions, Clock clock) {
        this.requests = requests;
        this.loans = loans;
        this.approvers = approvers;
        this.events = events;
        this.transactions = transactions;
        this.clock = clock;
    }

    /** The result may already be approved or refused, or may be waiting for a person. */
    public ExtensionRequest request(long loanId, int days) {
        ExtensionRequest request = transactions.run(() -> {
            Loan loan = loans.findById(loanId).orElseThrow(() -> new NotFoundException("loan", loanId));
            checkCanAsk(loan);
            ExtensionRequest created = new ExtensionRequest(requests.nextId(), loan, days);
            approvers.handle(created);
            return requests.save(created);
        });
        if (request.status() != ExtensionRequest.Status.PENDING) {
            events.publish(new ExtensionDecided(request));
        }
        return request;
    }

    public ExtensionRequest decide(long requestId, boolean approve, Role role, String decider) {
        ExtensionRequest request = transactions.run(() -> {
            ExtensionRequest found = requests.findById(requestId)
                    .orElseThrow(() -> new NotFoundException("extension request", requestId));
            found.loan().requireOpen();
            found.decide(approve, role, decider);
            return requests.save(found);
        });
        events.publish(new ExtensionDecided(request));
        return request;
    }

    public List<ExtensionRequest> pending() {
        return transactions.run(requests::findPending);
    }

    private void checkCanAsk(Loan loan) {
        loan.requireOpen();
        if (loan.isOverdue(LocalDate.now(clock))) {
            throw new RuleViolationException("An overdue loan cannot be extended");
        }
        if (requests.findPending().stream().anyMatch(pending -> pending.loan() == loan)) {
            throw new RuleViolationException("An earlier request for this loan is still waiting for an answer");
        }
    }
}
