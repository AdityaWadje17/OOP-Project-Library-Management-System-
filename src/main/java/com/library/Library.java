package com.library;

import com.library.domain.item.ItemFactory;
import com.library.domain.loan.ExtensionHandler;
import com.library.persistence.memory.InMemoryCopies;
import com.library.persistence.memory.InMemoryExtensionRequests;
import com.library.persistence.memory.InMemoryFines;
import com.library.persistence.memory.InMemoryHolds;
import com.library.persistence.memory.InMemoryItems;
import com.library.persistence.memory.InMemoryLoans;
import com.library.persistence.memory.InMemoryMembers;
import com.library.persistence.memory.InMemorySections;
import com.library.persistence.memory.LockTransactions;
import com.library.service.CatalogService;
import com.library.service.CirculationService;
import com.library.service.ExtensionService;
import com.library.service.HoldService;
import com.library.service.LibraryRules;
import com.library.service.MemberService;
import com.library.service.Transactions;
import com.library.service.event.AuditLog;
import com.library.service.event.EventPublisher;
import com.library.service.event.MemberNotifier;
import com.library.service.event.MessageSender;

import java.time.Clock;

/** Connects the services to in-memory storage. In stage 2 Spring takes over this job. */
public record Library(CatalogService catalog, MemberService members, CirculationService circulation,
                      HoldService holds, ExtensionService extensions, EventPublisher events, AuditLog auditLog) {

    public static Library inMemory(LibraryRules rules, Clock clock, MessageSender messages) {
        Transactions transactions = new LockTransactions();
        var items = new InMemoryItems();
        var copies = new InMemoryCopies();
        var members = new InMemoryMembers();
        var loans = new InMemoryLoans();

        AuditLog auditLog = new AuditLog(clock);
        EventPublisher events = new EventPublisher();
        events.subscribe(auditLog);
        events.subscribe(new MemberNotifier(messages));

        ExtensionHandler approvers = ExtensionHandler.chain(rules.automaticExtensionDays(),
                rules.librarianExtensionDays(), rules.adminExtensionDays());

        return new Library(
                new CatalogService(new InMemorySections(), items, copies,
                        new ItemFactory(rules.journalMaxLoanDays()), rules, events, transactions, clock),
                new MemberService(members, rules, transactions),
                new CirculationService(copies, members, loans, new InMemoryFines(), rules, events,
                        transactions, clock),
                new HoldService(new InMemoryHolds(), items, members, rules, events, transactions, clock),
                new ExtensionService(new InMemoryExtensionRequests(), loans, approvers, events,
                        transactions, clock),
                events, auditLog);
    }
}
