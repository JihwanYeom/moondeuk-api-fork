package kr.moondeuk.api.review.domain;

import lombok.Getter;

import java.time.Instant;
import java.util.List;

@Getter
public class QuizFolder {

    String id;
    String ownerId;
    SourceType sourceType;
    String sourceId;
    String name;
    boolean active;
    Instant createdAt;
    Instant updatedAt;
    List<Quiz> quizzes;

    public static QuizFolderCreation create(String ownerId, SourceType sourceType, String sourceId,
                                            String name, List<QuizCommand> commands) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
