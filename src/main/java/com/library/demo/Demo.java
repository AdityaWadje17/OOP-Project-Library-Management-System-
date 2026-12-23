package com.library.demo;

import com.library.Library;
import com.library.domain.LibraryException;
import com.library.domain.item.NewItem;
import com.library.domain.item.SearchQuery;
import com.library.domain.loan.Loan;
import com.library.domain.member.MemberType;
import com.library.domain.member.Role;
import com.library.service.LibraryRules;

import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

/** A scripted month at the library: issue, waitlist, late return, extensions and an e-book. */
public class Demo {
    private final PrintStream out;
    private final AdjustableClock clock = new AdjustableClock(LocalDate.of(2027, 1, 4));
    private final Library library;

    Demo(PrintStream out) {
        this.out = out;
        this.library = Library.inMemory(LibraryRules.load(), clock,
                (member, text) -> out.println("    message to " + member + ": " + text));
    }

    public static void main(String[] args) {
        new Demo(new PrintStream(System.out, true, StandardCharsets.UTF_8)).run();
    }

    void run() {
        var catalog = library.catalog();
        var desk = library.circulation();

        step("Stock the library");
        var software = catalog.addSection(catalog.root().id(), "Software");
        var design = catalog.addSection(software.id(), "Design");
        var cleanCode = catalog.addItem(design.id(),
                NewItem.book("Clean Code", "Robert C. Martin", new BigDecimal("600"), "9780132350884"));
        catalog.addCopy(cleanCode.id(), "CC-1");
        var gitanjali = catalog.addItem(catalog.root().id(),
                NewItem.ebook("Gitanjali", "Rabindranath Tagore", new BigDecimal("150"), "https://example.org/gitanjali"));
        catalog.addCopy(gitanjali.id(), "GT-L1");
        out.println("    available in Software: " + catalog.countAvailable(software)
                + ", in the whole library: " + catalog.countAvailable(catalog.root()));
        out.println("    search for author \"tagore\": "
                + catalog.search(SearchQuery.builder().author("tagore").availableOnly().build()));

        var asha = library.members().register("Asha", MemberType.STANDARD, false);
        var ravi = library.members().register("Ravi", MemberType.STUDENT, false);
        var meera = library.members().register("Meera", MemberType.STANDARD, true);

        step("Asha borrows the only copy of Clean Code");
        Loan ashaLoan = desk.issue("CC-1", asha.id());

        step("Ravi tries to borrow it too, then joins the waitlist, and so does Meera");
        attempt(() -> desk.issue("CC-1", ravi.id()));
        library.holds().place(cleanCode.id(), ravi.id());
        library.holds().place(cleanCode.id(), meera.id());

        step("Asha returns it 4 days late, and it is set aside for Ravi");
        clock.advanceDays(18);
        desk.returnCopy(ashaLoan.id());
        out.println("    CC-1 is now " + cleanCode.copies().getFirst().stateName());

        step("Ravi never comes, so it passes to Meera, who collects it");
        clock.advanceDays(4);
        library.holds().expirePickups();
        Loan meeraLoan = desk.issue("CC-1", meera.id());

        step("Meera asks for 7 more days, then for 10 more");
        library.extensions().request(meeraLoan.id(), 7);
        var request = library.extensions().request(meeraLoan.id(), 10);
        out.println("    second request is " + request.status() + ", needs a " + request.neededRole().orElseThrow());
        library.extensions().decide(request.id(), true, Role.LIBRARIAN, "Librarian Lata");

        step("Ravi borrows an e-book, which returns itself on the due date");
        Loan ebookLoan = desk.issue("GT-L1", ravi.id());
        clock.advanceDays(ebookLoan.item().loanDays(ravi.policy()));
        desk.returnDueEBooks();

        step("Audit log");
        library.auditLog().entries().forEach(entry -> out.println("    "
                + LocalDate.ofInstant(entry.happenedAt(), clock.getZone())
                + "  " + entry.event() + ": " + entry.details()));
    }

    private void step(String title) {
        out.println();
        out.println(LocalDate.now(clock) + "  " + title);
    }

    private void attempt(Runnable action) {
        try {
            action.run();
        } catch (LibraryException refused) {
            out.println("    refused: " + refused.getMessage());
        }
    }
}
