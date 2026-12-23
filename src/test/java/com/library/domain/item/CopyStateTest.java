package com.library.domain.item;

import com.library.domain.member.BasicPolicy;
import com.library.domain.member.Member;
import com.library.domain.member.MemberType;
import com.library.domain.member.NoFine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CopyStateTest {
    private static final LocalDate PICKUP_BY = LocalDate.of(2027, 1, 7);

    private final Member asha = member(1, "Asha");
    private final Member ravi = member(2, "Ravi");
    private final Book book = new Book(1, "Clean Code", "Robert C. Martin", new BigDecimal("600"), "9780132350884");

    /** All 20 pairs of state and move. Nobody else is waiting in any of them. */
    @ParameterizedTest(name = "{0} + {1} = {2}")
    @CsvSource({
            "Available, ISSUE,        Issued",
            "Available, GIVE_BACK,    refused",
            "Available, REPORT_LOST,  Lost",
            "Available, MARK_FOUND,   refused",
            "Available, RELEASE_HOLD, refused",
            "OnHold,    ISSUE,        Issued",
            "OnHold,    GIVE_BACK,    refused",
            "OnHold,    REPORT_LOST,  refused",
            "OnHold,    MARK_FOUND,   refused",
            "OnHold,    RELEASE_HOLD, Available",
            "Issued,    ISSUE,        refused",
            "Issued,    GIVE_BACK,    Available",
            "Issued,    REPORT_LOST,  Lost",
            "Issued,    MARK_FOUND,   refused",
            "Issued,    RELEASE_HOLD, refused",
            "Lost,      ISSUE,        refused",
            "Lost,      GIVE_BACK,    refused",
            "Lost,      REPORT_LOST,  refused",
            "Lost,      MARK_FOUND,   Available",
            "Lost,      RELEASE_HOLD, refused",
    })
    void everyStateAllowsOnlyItsOwnMoves(String start, Move move, String expected) {
        Copy copy = copyIn(start);

        if (expected.equals("refused")) {
            assertThrows(IllegalCopyMoveException.class, () -> perform(move, copy));
            assertEquals(start, copy.stateName(), "a refused move must not change the state");
        } else {
            perform(move, copy);
            assertEquals(expected, copy.stateName());
        }
    }

    @Test
    void aCopySetAsideCannotGoToAnotherMember() {
        Copy copy = copyIn("OnHold");

        assertThrows(IllegalCopyMoveException.class, () -> copy.issueTo(asha));
        assertEquals("OnHold", copy.stateName());
    }

    @Test
    void aReturnedCopyIsSetAsideWhenSomeoneIsWaiting() {
        Copy copy = copyIn("Issued");
        Hold hold = Hold.place(1, book, ravi, Instant.EPOCH);

        copy.giveBack(PICKUP_BY);

        assertSame(hold, copy.hold().orElseThrow());
        assertEquals(Hold.Status.READY, hold.status());
        assertEquals(PICKUP_BY, hold.expiresOn().orElseThrow());
    }

    @Test
    void aFoundCopyIsSetAsideWhenSomeoneIsWaiting() {
        Copy copy = copyIn("Lost");
        Hold hold = Hold.place(1, book, ravi, Instant.EPOCH);

        copy.markFound(PICKUP_BY);

        assertSame(hold, copy.hold().orElseThrow());
    }

    @Test
    void aNewCopyIsSetAsideWhenSomeoneIsWaiting() {
        copyIn("Issued");
        Hold hold = Hold.place(1, book, ravi, Instant.EPOCH);

        Copy second = book.addCopy(2, "B-2", PICKUP_BY);

        assertSame(hold, second.hold().orElseThrow());
    }

    private enum Move {
        ISSUE, GIVE_BACK, REPORT_LOST, MARK_FOUND, RELEASE_HOLD
    }

    private void perform(Move move, Copy copy) {
        switch (move) {
            case ISSUE -> copy.issueTo(ravi);
            case GIVE_BACK -> copy.giveBack(PICKUP_BY);
            case REPORT_LOST -> copy.reportLost();
            case MARK_FOUND -> copy.markFound(PICKUP_BY);
            case RELEASE_HOLD -> copy.releaseHold(PICKUP_BY);
        }
    }

    private Copy copyIn(String state) {
        Copy copy = book.addCopy(1, "B-1", PICKUP_BY);
        switch (state) {
            case "Available" -> { }
            case "Issued" -> copy.issueTo(asha);
            case "Lost" -> copy.reportLost();
            case "OnHold" -> {
                copy.issueTo(asha);
                Hold.place(99, book, ravi, Instant.EPOCH);
                copy.giveBack(PICKUP_BY);
            }
            default -> throw new IllegalArgumentException(state);
        }
        assertEquals(state, copy.stateName());
        return copy;
    }

    private static Member member(long id, String name) {
        return new Member(id, name, MemberType.STANDARD, new BasicPolicy(3, 14), new NoFine());
    }
}
