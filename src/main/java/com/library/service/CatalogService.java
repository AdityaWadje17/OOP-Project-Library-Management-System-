package com.library.service;

import com.library.domain.RuleViolationException;
import com.library.domain.item.CatalogIterator;
import com.library.domain.item.CatalogNode;
import com.library.domain.item.Copy;
import com.library.domain.item.ItemFactory;
import com.library.domain.item.LibraryItem;
import com.library.domain.item.NewItem;
import com.library.domain.item.SearchQuery;
import com.library.domain.item.Section;
import com.library.service.event.EventPublisher;
import com.library.service.event.LibraryEvent.HoldReady;
import com.library.service.repository.CopyRepository;
import com.library.service.repository.ItemRepository;
import com.library.service.repository.SectionRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** Sections, items, copies and search. */
public class CatalogService {
    private final SectionRepository sections;
    private final ItemRepository items;
    private final CopyRepository copies;
    private final ItemFactory factory;
    private final LibraryRules rules;
    private final EventPublisher events;
    private final Transactions transactions;
    private final Clock clock;
    private final Section root;

    public CatalogService(SectionRepository sections, ItemRepository items, CopyRepository copies,
                          ItemFactory factory, LibraryRules rules, EventPublisher events,
                          Transactions transactions, Clock clock) {
        this.sections = sections;
        this.items = items;
        this.copies = copies;
        this.factory = factory;
        this.rules = rules;
        this.events = events;
        this.transactions = transactions;
        this.clock = clock;
        this.root = transactions.run(() -> sections.save(new Section(sections.nextId(), "Library")));
    }

    /** The top section, which contains everything else. */
    public Section root() {
        return root;
    }

    public Section addSection(long parentId, String name) {
        return transactions.run(() -> {
            Section parent = section(parentId);
            Section section = new Section(sections.nextId(), name);
            parent.add(section);
            return sections.save(section);
        });
    }

    public LibraryItem addItem(long sectionId, NewItem request) {
        return transactions.run(() -> {
            Section section = section(sectionId);
            LibraryItem item = factory.create(items.nextId(), request);
            section.add(item);
            return items.save(item);
        });
    }

    /** Adds a copy, which goes straight to the first waiting member if there is one. */
    public Copy addCopy(long itemId, String barcode) {
        Copy copy = transactions.run(() -> {
            LibraryItem item = items.findById(itemId).orElseThrow(() -> new NotFoundException("item", itemId));
            if (copies.findByBarcode(barcode).isPresent()) {
                throw new RuleViolationException("Barcode " + barcode + " is already in use");
            }
            LocalDate pickupBy = LocalDate.now(clock).plusDays(rules.pickupDays());
            return copies.save(item.addCopy(copies.nextId(), barcode, pickupBy));
        });
        copy.hold().ifPresent(hold -> events.publish(new HoldReady(hold)));
        return copy;
    }

    public List<LibraryItem> search(SearchQuery query) {
        return transactions.run(() -> {
            List<LibraryItem> found = new ArrayList<>();
            for (Iterator<LibraryItem> all = new CatalogIterator(root); all.hasNext(); ) {
                LibraryItem item = all.next();
                if (query.matches(item)) {
                    found.add(item);
                }
            }
            return found;
        });
    }

    /** Works the same for one item and for a whole section. */
    public int countAvailable(CatalogNode node) {
        return transactions.run(node::countAvailable);
    }

    private Section section(long id) {
        return sections.findById(id).orElseThrow(() -> new NotFoundException("section", id));
    }
}
