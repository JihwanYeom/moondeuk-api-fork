package kr.moondeuk.api.review.api.dto;

import kr.moondeuk.api.review.domain.QuizGenerationJob;
import kr.moondeuk.api.review.domain.QuizGenerationStatus;

public record JobResponse(QuizGenerationStatus status, int progress, String folderId, String errorMessage) {

    public static JobResponse from(QuizGenerationJob job) {
        return new JobResponse(job.getStatus(), job.getProgress(), job.getFolderId(), job.getErrorMessage());
    }
}
