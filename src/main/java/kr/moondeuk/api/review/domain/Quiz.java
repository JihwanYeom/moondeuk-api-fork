package kr.moondeuk.api.review.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import kr.moondeuk.api.review.exception.EmptyQuizAnswerException;
import kr.moondeuk.api.review.exception.EmptyQuizQuestionException;
import lombok.Getter;

import java.time.Instant;

@Entity
@Table(name = "quiz")
@Getter
public class Quiz {

    @Id
    @Column(name = "quiz_id")
    String id;

    // 연관관계 소유 측은 QuizFolder의 @JoinColumn — 여기서는 읽기 전용
    @Column(name = "folder_id", insertable = false, updatable = false)
    String folderId;

    @Column(nullable = false, columnDefinition = "TEXT")
    String question;

    @Column(nullable = false, columnDefinition = "TEXT")
    String answer;

    @Column(nullable = false)
    boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    protected Quiz() {
    }

    Quiz(String id, String folderId, String question, String answer,
         boolean active, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.folderId = folderId;
        this.question = question;
        this.answer = answer;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static boolean isValidQuestion (String question) {
        return question != null && !question.isBlank();
    }

    public static boolean isValidAnswer (String answer) {
        return answer != null && !answer.isBlank();
    }

    public void editQuestion(String question) {
        if (!Quiz.isValidQuestion(question)){
            throw new EmptyQuizQuestionException();
        }
        this.question = question;
        this.updatedAt = Instant.now();
    }

    public void editAnswer(String answer) {
        if (!Quiz.isValidAnswer(answer)){
            throw new EmptyQuizAnswerException();
        }
        this.answer = answer;
        this.updatedAt = Instant.now();
    }
}
