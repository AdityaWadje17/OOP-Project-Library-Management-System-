package com.library.service;

import com.library.domain.RuleViolationException;
import com.library.domain.item.LibraryItem;
import com.library.domain.loan.ExtensionRequest;
import com.library.domain.loan.ExtensionRequest.Status;
import com.library.domain.loan.Loan;
import com.library.domain.member.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExtensionServiceTest extends LibraryTestBase {
    private LibraryItem book;
    private Loan loan;
    private LocalDate firstDue;

    @BeforeEach
    void ashaHasALoan() {
        book = book("Gora", "G-1");
        loan = desk.issue("G-1", standard("Asha").id());
        firstDue = loan.dueOn();
    }

    @ParameterizedTest(name = "{0} days: {1}, decided by {2}")
    @CsvSource({
            "7,          APPROVED, ",
            "8,          PENDING,  LIBRARIAN",
            "21,         PENDING,  LIBRARIAN",
            "22,         PENDING,  ADMIN",
            "60,         PENDING,  ADMIN",
            "61,         REFUSED,  ",
            "2147483647, REFUSED,  ",
    })
    void requestsReachTheLowestLevelAllowedToApprove(int days, Status status, Role neededRole) {
        ExtensionRequest request = extensions.request(loan.id(), days);

        assertEquals(status, request.status());
        assertEquals(neededRole, request.neededRole().orElse(null));
        assertEquals(status == Status.APPROVED ? firstDue.plusDays(days) : firstDue, loan.dueOn());
    }

    @Test
    void aShortRequestNeedsALibrarianWhenSomeoneIsWaiting() {
        holds.place(book.id(), standard("Ravi").id());

        assertEquals(Role.LIBRARIAN, extensions.request(loan.id(), 1).neededRole().orElseThrow());
    }

    @Test
    void repeatedShortRequestsCountTogether() {
        extensions.request(loan.id(), 7);

        ExtensionRequest second = extensions.request(loan.id(), 1);

        assertEquals(Role.LIBRARIAN, second.neededRole().orElseThrow());
    }

    @Test
    void aRequestTotallingOverSixtyDaysIsRefused() {
        extensions.request(loan.id(), 7);

        assertEquals(Status.REFUSED, extensions.request(loan.id(), 54).status());

        // The refused 54 days do not count towards the total.
        assertEquals(Role.ADMIN, extensions.request(loan.id(), 53).neededRole().orElseThrow());
    }

    @Test
    void onlyAHighEnoughRoleCanDecide() {
        ExtensionRequest request = extensions.request(loan.id(), 30);

        assertThrows(RuleViolationException.class,
                () -> extensions.decide(request.id(), true, Role.LIBRARIAN, "Lata"));
        assertEquals(firstDue, loan.dueOn());

        extensions.decide(request.id(), true, Role.ADMIN, "Arjun");
        assertEquals(firstDue.plusDays(30), loan.dueOn());
        assertEquals("Arjun", request.decidedBy().orElseThrow());
        assertThrows(RuleViolationException.class,
                () -> extensions.decide(request.id(), true, Role.ADMIN, "Arjun"), "decided twice");
        assertEquals(firstDue.plusDays(30), loan.dueOn());
    }

    @Test
    void aRefusalLeavesTheDueDateAlone() {
        ExtensionRequest request = extensions.request(loan.id(), 10);

        extensions.decide(request.id(), false, Role.ADMIN, "Arjun");

        assertEquals(Status.REFUSED, request.status());
        assertEquals(firstDue, loan.dueOn());
    }

    @Test
    void onlyOneRequestCanWaitAtATime() {
        extensions.request(loan.id(), 10);

        assertThrows(RuleViolationException.class, () -> extensions.request(loan.id(), 5));
    }

    @Test
    void aRequestEndsWithItsLoan() {
        ExtensionRequest request = extensions.request(loan.id(), 10);
        assertEquals(1, extensions.pending().size());

        desk.returnCopy(loan.id());

        assertTrue(extensions.pending().isEmpty());
        assertThrows(RuleViolationException.class,
                () -> extensions.decide(request.id(), true, Role.ADMIN, "Arjun"));
        assertThrows(RuleViolationException.class, () -> extensions.request(loan.id(), 5));
    }

    @Test
    void anOverdueLoanCannotBeExtended() {
        clock.advanceDays(15);

        assertThrows(RuleViolationException.class, () -> extensions.request(loan.id(), 5));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -5})
    void theNumberOfDaysMustBePositive(int days) {
        assertThrows(IllegalArgumentException.class, () -> extensions.request(loan.id(), days));
    }
}
