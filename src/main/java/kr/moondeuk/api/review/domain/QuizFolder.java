package kr.moondeuk.api.review.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import kr.moondeuk.api.review.exception.NoValidQuizException;
import kr.moondeuk.api.review.exception.QuizNotFoundException;
import lombok.Getter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;


@Entity
@Table(name = "quiz_folder")
@Getter
public class QuizFolder {

    @Id
    @Column(name = "folder_id")
    String id;

    @Column(name = "owner_id", nullable = false)
    String ownerId;

    @Enumerated(EnumType.STRING)
    @Column(name = "source_type", nullable = false)
    SourceType sourceType;

    @Column(name = "source_id", nullable = false)
    String sourceId;

    @Column(nullable = false, length = 1024)
    String name;

    @Column(nullable = false)
    boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    Instant updatedAt;

    // 폴더가 소유 측 — Quiz.folderId는 읽기 전용 매핑
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "folder_id")
    List<Quiz> quizzes;

    protected QuizFolder() {
    }

    QuizFolder(String id, String ownerId, SourceType sourceType, String sourceId,
               String name, boolean active, Instant createdAt, Instant updatedAt,
               List<Quiz> quizzes) {
        this.id = id;
        this.ownerId = ownerId;
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.name = name;
        this.active = active;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.quizzes = quizzes;
    }

    public static QuizFolderCreation create(String ownerId, SourceType sourceType, String sourceId,
                                            String name, List<QuizCommand> commands) {

        // TODO: UUID V7로 변경해야함
        String folderId = UUID.randomUUID().toString();
        Instant now = Instant.now();

        List<Quiz> quizzes = new ArrayList<>();
        int skippedCount = 0;
        for (QuizCommand command : commands) {
            if (!command.isValid()) {
                skippedCount++;
                continue;
            }
            quizzes.add(QuizFolder.draftToQuiz(command, folderId, now));
        }

        if (quizzes.isEmpty()) {
            throw new NoValidQuizException();
        }

        QuizFolder folder = new QuizFolder(folderId, ownerId, sourceType, sourceId,
                name, true, now, now, quizzes);
        return new QuizFolderCreation(folder, skippedCount);
    }

    public static Quiz draftToQuiz(QuizCommand command, String folderId, Instant now) {
        return new Quiz(UUID.randomUUID().toString(), folderId,
                command.question(), command.answer(), true, now, now);
    }


    public void editQuizQuestion(String quizId, String newQuestion) {
        Quiz quiz = this.getQuiz(quizId)
                .orElseThrow(() -> new QuizNotFoundException(quizId));
        quiz.editQuestion(newQuestion);
    }

    public void editQuizAnswer(String quizId, String newAnswer) {
        Quiz quiz = this.getQuiz(quizId)
                .orElseThrow(() -> new QuizNotFoundException(quizId));
        quiz.editAnswer(newAnswer);
    }

    public Optional<Quiz> getQuiz(String quizId){
        return quizzes.stream()
                .filter(q -> q.getId().equals(quizId))
                .findFirst();
    }

    public boolean isValidQuiz(Quiz quiz) {
        return Quiz.isValidAnswer(quiz.getAnswer()) && Quiz.isValidQuestion(quiz.getQuestion());
    }

    public String addQuiz(Quiz quiz) {
        quizzes.add(quiz);
        return quiz.getId();
    }

    public int addQuiz(List<Quiz> quizzes) {
        this.quizzes.addAll(quizzes);
        return quizzes.size();
    }

    public void addQuiz(QuizCommand draft) {
        Quiz quiz = QuizFolder.draftToQuiz(draft, this.id, Instant.now());
        quizzes.add(quiz);
    }

    public Optional<String> removeQuiz(String quizId) {
        quizzes.removeIf(q -> q.getId().equals(quizId));
        return  quizzes.isEmpty() ? Optional.empty() : Optional.of(quizId);
    }
}
