package com.library.service.event;

import com.library.domain.member.Member;

/** Delivers a message to a member. The console demo prints it, and stage 4 will send email. */
@FunctionalInterface
public interface MessageSender {
    void send(Member member, String text);
}
