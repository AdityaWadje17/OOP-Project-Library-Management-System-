package com.library.service;

import com.library.domain.loan.Loan;
import com.library.service.event.AuditLog;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EventsTest extends LibraryTestBase {

    @Test
    void issueAndReturnAreAnnouncedInOrder() {
        var book = book("Gora", "G-1");
        Loan loan = desk.issue("G-1", standard("Asha").id());
        holds.place(book.id(), standard("Ravi").id());
        clock.advanceDays(16);
        desk.returnCopy(loan.id());

        assertEquals(List.of(
                "Asha: You borrowed Gora. It is due on 2027-01-18.",
                "Asha: You returned Gora. You owe ₹10.",
                "Ravi: Gora is ready. Please collect it by 2027-01-23."), messages);
        assertEquals(List.of("CopyIssued", "CopyReturned", "HoldReady"),
                library.auditLog().entries().stream().map(AuditLog.Entry::event).toList());
    }

    @Test
    void aRefusedIssueAnnouncesNothing() {
        book("Gora", "G-1");
        desk.reportLost("G-1");
        int before = library.auditLog().entries().size();

        try {
            desk.issue("G-1", standard("Asha").id());
        } catch (RuntimeException expected) {
            // The refusal itself is tested elsewhere.
        }

        assertEquals(before, library.auditLog().entries().size());
    }

    @Test
    void aFailingListenerCannotUndoAReturnOrSilenceOthers() {
        book("Gora", "G-1");
        Loan loan = desk.issue("G-1", standard("Asha").id());
        library.events().subscribe(event -> {
            throw new IllegalStateException("mail server is down (this stack trace is part of the test)");
        });
        library.events().subscribe(event -> messages.add("later listener"));

        desk.returnCopy(loan.id());

        assertFalse(loan.isOpen());
        assertEquals("later listener", messages.getLast());
    }
}
