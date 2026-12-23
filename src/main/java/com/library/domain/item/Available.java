package com.library.domain.item;

import com.library.domain.member.Member;

/** On the shelf. */
final class Available implements CopyState {
    @Override
    public void issueTo(Copy copy, Member member) {
        copy.become(new Issued());
    }

    @Override
    public void reportLost(Copy copy) {
        copy.become(new Lost());
    }
}
