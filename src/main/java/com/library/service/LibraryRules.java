package com.library.service;

import com.library.domain.member.BasicPolicy;
import com.library.domain.member.BorrowingPolicy;
import com.library.domain.member.DailyFine;
import com.library.domain.member.ExtraLoans;
import com.library.domain.member.FineStrategy;
import com.library.domain.member.GracePeriodFine;
import com.library.domain.member.LongerLoans;
import com.library.domain.member.MemberType;
import com.library.domain.member.NoFine;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Properties;

/** The library's numbers, read from library.properties so that no rule is buried in code. */
public record LibraryRules(
        Map<MemberType, BorrowingPolicy> policies,
        Map<MemberType, FineStrategy> fineRules,
        int premiumExtraLoans,
        int premiumExtraDays,
        int journalMaxLoanDays,
        int pickupDays,
        BigDecimal blockedAtUnpaidFines,
        int automaticExtensionDays,
        int librarianExtensionDays,
        int adminExtensionDays) {

    public LibraryRules {
        policies = Map.copyOf(policies);
        fineRules = Map.copyOf(fineRules);
    }

    public static LibraryRules load() {
        try (InputStream file = LibraryRules.class.getResourceAsStream("/library.properties")) {
            if (file == null) {
                throw new IllegalStateException("library.properties is missing");
            }
            Properties properties = new Properties();
            properties.load(file);
            return from(properties);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static LibraryRules from(Properties properties) {
        Map<MemberType, BorrowingPolicy> policies = new EnumMap<>(MemberType.class);
        Map<MemberType, FineStrategy> fineRules = new EnumMap<>(MemberType.class);
        for (MemberType type : MemberType.values()) {
            String prefix = "member." + type.name().toLowerCase() + ".";
            policies.put(type, new BasicPolicy(
                    whole(properties, prefix + "max-loans"),
                    whole(properties, prefix + "loan-days")));
            fineRules.put(type, fineRule(
                    number(properties, prefix + "fine-per-day"),
                    whole(properties, prefix + "grace-days")));
        }
        return new LibraryRules(policies, fineRules,
                whole(properties, "premium.extra-loans"),
                whole(properties, "premium.extra-days"),
                whole(properties, "journal.max-loan-days"),
                whole(properties, "hold.pickup-days"),
                number(properties, "borrowing.blocked-at-unpaid-fines"),
                whole(properties, "extension.automatic-days"),
                whole(properties, "extension.librarian-days"),
                whole(properties, "extension.admin-days"));
    }

    public BorrowingPolicy policyFor(MemberType type, boolean premium) {
        BorrowingPolicy basic = policies.get(type);
        return premium
                ? new LongerLoans(new ExtraLoans(basic, premiumExtraLoans), premiumExtraDays)
                : basic;
    }

    public FineStrategy fineRuleFor(MemberType type) {
        return fineRules.get(type);
    }

    private static FineStrategy fineRule(BigDecimal perDay, int graceDays) {
        if (perDay.signum() == 0) {
            return new NoFine();
        }
        return graceDays == 0 ? new DailyFine(perDay) : new GracePeriodFine(graceDays, perDay);
    }

    private static int whole(Properties properties, String key) {
        return number(properties, key).intValueExact();
    }

    private static BigDecimal number(Properties properties, String key) {
        String value = properties.getProperty(key);
        try {
            BigDecimal number = new BigDecimal(value.strip());
            if (number.signum() >= 0) {
                return number;
            }
        } catch (NullPointerException | NumberFormatException e) {
            // Reported below, together with negative numbers.
        }
        throw new IllegalArgumentException(key + " must be a number of zero or more, but is " + value);
    }
}
