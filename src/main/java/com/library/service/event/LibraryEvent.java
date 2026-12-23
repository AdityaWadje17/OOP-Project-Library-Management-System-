package com.library.service.event;

import com.library.domain.item.Copy;
import com.library.domain.item.Hold;
import com.library.domain.loan.ExtensionRequest;
import com.library.domain.loan.Fine;
import com.library.domain.loan.Loan;

import java.util.Optional;

/** Something that has already happened. Events are published only after the change is saved. */
public sealed interface LibraryEvent {

    /** One line for the audit log. */
    String details();

    record CopyIssued(Loan loan) implements LibraryEvent {
        @Override
        public String details() {
            return loan.copy() + " to " + loan.member() + ", due " + loan.dueOn();
        }
    }

    record CopyReturned(Loan loan, Optional<Fine> fine) implements LibraryEvent {
        @Override
        public String details() {
            return loan.copy() + " by " + loan.member() + charge(fine);
        }
    }

    /** The loan is empty if the copy went missing from the shelf. */
    record CopyLost(Copy copy, Optional<Loan> loan, Optional<Fine> fine) implements LibraryEvent {
        @Override
        public String details() {
            return copy + loan.map(l -> " while with " + l.member()).orElse(" from the shelf") + charge(fine);
        }
    }

    record HoldReady(Hold hold) implements LibraryEvent {
        @Override
        public String details() {
            return hold.setAside().orElseThrow() + " for " + hold.member()
                    + " until " + hold.expiresOn().orElseThrow();
        }
    }

    record ExtensionDecided(ExtensionRequest request) implements LibraryEvent {
        @Override
        public String details() {
            return request.days() + " days for " + request.loan().copy() + ", "
                    + request.status().name().toLowerCase() + " by " + request.decidedBy().orElseThrow();
        }
    }

    private static String charge(Optional<Fine> fine) {
        return fine.map(f -> ", charged ₹" + f.amount().toPlainString()).orElse("");
    }
}
