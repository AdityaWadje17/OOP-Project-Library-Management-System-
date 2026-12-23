package com.library.service;

import com.library.domain.item.Copy;
import com.library.domain.item.Hold;
import com.library.domain.item.LibraryItem;
import com.library.domain.member.Member;
import com.library.service.event.EventPublisher;
import com.library.service.event.LibraryEvent.HoldReady;
import com.library.service.repository.HoldRepository;
import com.library.service.repository.ItemRepository;
import com.library.service.repository.MemberRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** The waitlist. */
public class HoldService {
    private final HoldRepository holds;
    private final ItemRepository items;
    private final MemberRepository members;
    private final LibraryRules rules;
    private final EventPublisher events;
    private final Transactions transactions;
    private final Clock clock;

    public HoldService(HoldRepository holds, ItemRepository items, MemberRepository members, LibraryRules rules,
                       EventPublisher events, Transactions transactions, Clock clock) {
        this.holds = holds;
        this.items = items;
        this.members = members;
        this.rules = rules;
        this.events = events;
        this.transactions = transactions;
        this.clock = clock;
    }

    public Hold place(long itemId, long memberId) {
        return transactions.run(() -> {
            LibraryItem item = items.findById(itemId).orElseThrow(() -> new NotFoundException("item", itemId));
            Member member = members.findById(memberId)
                    .orElseThrow(() -> new NotFoundException("member", memberId));
            return holds.save(Hold.place(holds.nextId(), item, member, clock.instant()));
        });
    }

    public void cancel(long holdId) {
        Optional<Hold> next = transactions.run(() -> {
            Hold hold = holds.findById(holdId).orElseThrow(() -> new NotFoundException("hold", holdId));
            hold.cancel(pickupBy());
            holds.save(hold);
            return nextInLine(hold);
        });
        next.ifPresent(hold -> events.publish(new HoldReady(hold)));
    }

    /** Passes on every copy that was not collected in time. Meant to run once a day. */
    public List<Hold> expirePickups() {
        List<Hold> expired = transactions.run(() -> {
            List<Hold> over = holds.findPickupOver(LocalDate.now(clock));
            over.forEach(hold -> {
                hold.expire(pickupBy());
                holds.save(hold);
            });
            return over;
        });
        expired.forEach(hold -> nextInLine(hold).ifPresent(next -> events.publish(new HoldReady(next))));
        return expired;
    }

    /** Whoever the ended hold's copy was passed to. */
    private static Optional<Hold> nextInLine(Hold ended) {
        return ended.setAside().flatMap(Copy::hold);
    }

    private LocalDate pickupBy() {
        return LocalDate.now(clock).plusDays(rules.pickupDays());
    }
}
