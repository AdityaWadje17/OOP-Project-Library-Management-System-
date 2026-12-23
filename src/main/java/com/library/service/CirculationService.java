package com.library.service;

import com.library.domain.RuleViolationException;
import com.library.domain.item.Copy;
import com.library.domain.item.Hold;
import com.library.domain.loan.Fine;
import com.library.domain.loan.Loan;
import com.library.domain.member.Member;
import com.library.service.event.EventPublisher;
import com.library.service.event.LibraryEvent.CopyIssued;
import com.library.service.event.LibraryEvent.CopyLost;
import com.library.service.event.LibraryEvent.CopyReturned;
import com.library.service.event.LibraryEvent.HoldReady;
import com.library.service.repository.CopyRepository;
import com.library.service.repository.FineRepository;
import com.library.service.repository.LoanRepository;
import com.library.service.repository.MemberRepository;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** The desk: issue, return, lost and found copies, and fines. */
public class CirculationService {
    /** What happened at a return, so the desk can tell the member and shelve the copy correctly. */
    public record ReturnReceipt(Loan loan, Optional<Fine> fine, Optional<Hold> setAsideFor) {
    }

    private final CopyRepository copies;
    private final MemberRepository members;
    private final LoanRepository loans;
    private final FineRepository fines;
    private final LibraryRules rules;
    private final EventPublisher events;
    private final Transactions transactions;
    private final Clock clock;

    public CirculationService(CopyRepository copies, MemberRepository members, LoanRepository loans,
                              FineRepository fines, LibraryRules rules, EventPublisher events,
                              Transactions transactions, Clock clock) {
        this.copies = copies;
        this.members = members;
        this.loans = loans;
        this.fines = fines;
        this.rules = rules;
        this.events = events;
        this.transactions = transactions;
        this.clock = clock;
    }

    public Loan issue(String barcode, long memberId) {
        Loan loan = transactions.run(() -> {
            Copy copy = copy(barcode);
            Member member = member(memberId);
            member.checkCanBorrow(loans.findOpenByMember(member).size(), unpaidTotal(member),
                    rules.blockedAtUnpaidFines());
            checkNoOtherCopySetAside(copy, member);

            copy.issueTo(member);
            LocalDate today = today();
            LocalDate dueOn = today.plusDays(copy.item().loanDays(member.policy()));
            return loans.save(new Loan(loans.nextId(), copy, member, today, dueOn));
        });
        events.publish(new CopyIssued(loan));
        return loan;
    }

    public ReturnReceipt returnCopy(long loanId) {
        ReturnReceipt receipt = transactions.run(() -> closeLoan(loan(loanId)));
        publish(receipt);
        return receipt;
    }

    /** Ends every e-book loan that has reached its due date. Meant to run once a day. */
    public List<ReturnReceipt> returnDueEBooks() {
        List<ReturnReceipt> receipts = transactions.run(() -> loans.findOpen().stream()
                .filter(loan -> loan.item().returnsItself() && !today().isBefore(loan.dueOn()))
                .map(this::closeLoan)
                .toList());
        receipts.forEach(this::publish);
        return receipts;
    }

    /**
     * Records a missing copy. If it was on loan, the loan ends and the member is
     * charged the replacement price, so losing a book never costs less than returning it late.
     */
    public Optional<Fine> reportLost(String barcode) {
        CopyLost lost = transactions.run(() -> {
            Copy copy = copy(barcode);
            Optional<Loan> loan = loans.findOpenByCopy(copy);
            copy.reportLost();
            loan.ifPresent(l -> l.close(today()));
            Optional<Fine> fine = loan
                    .filter(l -> l.item().accruesFine())
                    .flatMap(l -> charge(l, l.item().replacementPrice()));
            return new CopyLost(copy, loan, fine);
        });
        events.publish(lost);
        return lost.fine();
    }

    /** Puts a lost copy back into use. Any charge for losing it stays until a librarian settles it. */
    public Copy markFound(String barcode) {
        Copy copy = transactions.run(() -> {
            Copy found = copy(barcode);
            found.markFound(pickupBy());
            return found;
        });
        copy.hold().ifPresent(hold -> events.publish(new HoldReady(hold)));
        return copy;
    }

    public void payFine(long fineId) {
        transactions.run(() -> {
            Fine fine = fines.findById(fineId).orElseThrow(() -> new NotFoundException("fine", fineId));
            fine.markPaid(today());
            return fines.save(fine);
        });
    }

    public List<Loan> openLoans(long memberId) {
        return transactions.run(() -> loans.findOpenByMember(member(memberId)));
    }

    public BigDecimal unpaidFines(long memberId) {
        return transactions.run(() -> unpaidTotal(member(memberId)));
    }

    private ReturnReceipt closeLoan(Loan loan) {
        loan.close(today());
        loan.copy().giveBack(pickupBy());
        loans.save(loan);
        return new ReturnReceipt(loan, charge(loan, loan.lateFine(today())), loan.copy().hold());
    }

    private Optional<Fine> charge(Loan loan, BigDecimal amount) {
        return amount.signum() > 0
                ? Optional.of(fines.save(new Fine(fines.nextId(), loan, amount)))
                : Optional.empty();
    }

    private void publish(ReturnReceipt receipt) {
        events.publish(new CopyReturned(receipt.loan(), receipt.fine()));
        receipt.setAsideFor().ifPresent(hold -> events.publish(new HoldReady(hold)));
    }

    /** Otherwise the member would leave with one copy while another sat waiting for them. */
    private static void checkNoOtherCopySetAside(Copy copy, Member member) {
        copy.item().activeHoldOf(member)
                .flatMap(Hold::setAside)
                .filter(setAside -> setAside != copy)
                .ifPresent(setAside -> {
                    throw new RuleViolationException(setAside + " is set aside for " + member + ", so issue that one");
                });
    }

    private BigDecimal unpaidTotal(Member member) {
        return fines.findUnpaidByMember(member).stream().map(Fine::amount).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private LocalDate today() {
        return LocalDate.now(clock);
    }

    private LocalDate pickupBy() {
        return today().plusDays(rules.pickupDays());
    }

    private Copy copy(String barcode) {
        return copies.findByBarcode(barcode).orElseThrow(() -> new NotFoundException("copy", barcode));
    }

    private Member member(long id) {
        return members.findById(id).orElseThrow(() -> new NotFoundException("member", id));
    }

    private Loan loan(long id) {
        return loans.findById(id).orElseThrow(() -> new NotFoundException("loan", id));
    }
}
