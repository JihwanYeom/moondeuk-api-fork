package kr.moondeuk.api.member.domain;

import lombok.Getter;

import java.time.Instant;

@Getter
public class Member {
    String memberId;
    LoginProvider provider;
    String externalSubject;
    Email email;
    Boolean onboardCompleted;
    Instant createdAt;
}
