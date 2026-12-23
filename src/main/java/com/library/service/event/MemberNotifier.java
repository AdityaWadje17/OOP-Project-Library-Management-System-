package com.library.service.event;

import com.library.domain.loan.Fine;

import java.util.Optional;

/** Turns events into messages for the member they concern. */
public class MemberNotifier implements LibraryEventListener {
    private final MessageSender sender;

    public MemberNotifier(MessageSender sender) {
        this.sender = sender;
    }

    @Override
    public void on(LibraryEvent event) {
        switch (event) {
            case LibraryEvent.CopyIssued(var loan) -> sender.send(loan.member(),
                    "You borrowed " + loan.item() + ". It is due on " + loan.dueOn() + ".");
            case LibraryEvent.CopyReturned(var loan, var fine) -> sender.send(loan.member(),
                    "You returned " + loan.item() + "." + charge(fine));
            case LibraryEvent.CopyLost(var copy, var loan, var fine) -> loan.ifPresent(l -> sender.send(l.member(),
                    copy.item() + " was reported lost." + charge(fine)));
            case LibraryEvent.HoldReady(var hold) -> sender.send(hold.member(),
                    hold.item() + " is ready. Please collect it by " + hold.expiresOn().orElseThrow() + ".");
            case LibraryEvent.ExtensionDecided(var request) -> sender.send(request.loan().member(),
                    "Your request for " + request.days() + " more days with " + request.loan().item() + " was "
                            + request.status().name().toLowerCase() + ". It is due on " + request.loan().dueOn() + ".");
        }
    }

    private static String charge(Optional<Fine> fine) {
        return fine.map(f -> " You owe ₹" + f.amount().toPlainString() + ".").orElse("");
    }
}
