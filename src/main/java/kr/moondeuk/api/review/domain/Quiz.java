package kr.moondeuk.api.review.domain;

import lombok.Getter;

import java.time.Instant;

@Getter
public class Quiz {
    String id;
    String folderId;
    String question;
    String answer;
    boolean active;
    Instant createdAt;
    Instant updatedAt;
}
