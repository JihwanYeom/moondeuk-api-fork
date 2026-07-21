package kr.moondeuk.api.review.api.dto;

import kr.moondeuk.api.review.application.dto.StartedJob;

import java.util.List;

public record StartedJobsResponse(List<StartedJobResponse> jobs) {

    public record StartedJobResponse(String notionPageId, String jobId) {
    }

    public static StartedJobsResponse from(List<StartedJob> jobs) {
        return new StartedJobsResponse(jobs.stream()
                .map(job -> new StartedJobResponse(job.notionPageId(), job.jobId()))
                .toList());
    }
}
