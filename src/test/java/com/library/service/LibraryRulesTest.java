package com.library.service;

import com.library.domain.member.DailyFine;
import com.library.domain.member.GracePeriodFine;
import com.library.domain.member.MemberType;
import com.library.domain.member.NoFine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LibraryRulesTest {
    private final LibraryRules rules = LibraryRules.load();

    @ParameterizedTest
    @CsvSource({
            "STANDARD, false, 3, 14", "STUDENT, false, 5, 21", "CHILD, false, 2, 14",
            "STANDARD, true,  5, 21", "STUDENT, true,  7, 28", "CHILD, true,  4, 21",
    })
    void theFileMatchesThePlan(MemberType type, boolean premium, int maxLoans, int loanDays) {
        assertEquals(maxLoans, rules.policyFor(type, premium).maxLoans());
        assertEquals(loanDays, rules.policyFor(type, premium).loanDays());
    }

    @Test
    void eachMemberTypeHasItsOwnFineRule() {
        assertEquals(new DailyFine(new BigDecimal("5")), rules.fineRuleFor(MemberType.STANDARD));
        assertEquals(new GracePeriodFine(3, new BigDecimal("2")), rules.fineRuleFor(MemberType.STUDENT));
        assertEquals(new NoFine(), rules.fineRuleFor(MemberType.CHILD));
    }

    @Test
    void aMissingOrBadNumberNamesItsKey() {
        var error = assertThrows(IllegalArgumentException.class, () -> LibraryRules.from(new Properties()));

        assertTrue(error.getMessage().contains("member.standard.max-loans"));
    }
}
