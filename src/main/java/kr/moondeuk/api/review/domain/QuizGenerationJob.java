package kr.moondeuk.api.review.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

// 노션 페이지 1개 → 퀴즈 폴더 1개를 만드는 비동기 잡. 진행률은 0→30(추출)→50(S3)→80(LLM)→100.
@Entity
@Table(name = "quiz_generation_job")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class QuizGenerationJob {

    @Id
    @Column(name = "job_id")
    private String id;

    @Column(name = "member_id", nullable = false)
    private String memberId;

    @Column(name = "connection_id", nullable = false)
    private String connectionId;

    @Column(name = "source_reference", nullable = false)
    private String sourceReference;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuizGenerationStatus status;

    @Column(nullable = false)
    private int progress;

    @Column(name = "folder_id")
    private String folderId;

    @Column(name = "error_message", length = 1024)
    private String errorMessage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public static QuizGenerationJob start(String memberId, String connectionId, String sourceReference) {
        QuizGenerationJob job = new QuizGenerationJob();
        job.id = UUID.randomUUID().toString();
        job.memberId = memberId;
        job.connectionId = connectionId;
        job.sourceReference = sourceReference;
        job.status = QuizGenerationStatus.PENDING;
        job.progress = 0;
        job.createdAt = Instant.now();
        return job;
    }

    public void run() {
        this.status = QuizGenerationStatus.RUNNING;
    }

    public void updateProgress(int progress) {
        this.progress = progress;
    }

    public void succeed(String folderId) {
        this.status = QuizGenerationStatus.SUCCEEDED;
        this.progress = 100;
        this.folderId = folderId;
    }

    public void fail(String errorMessage) {
        this.status = QuizGenerationStatus.FAILED;
        this.errorMessage = errorMessage;
    }

    public boolean isOwnedBy(String memberId) {
        return this.memberId.equals(memberId);
    }

    public boolean isUnfinished() {
        return status == QuizGenerationStatus.PENDING || status == QuizGenerationStatus.RUNNING;
    }
}
