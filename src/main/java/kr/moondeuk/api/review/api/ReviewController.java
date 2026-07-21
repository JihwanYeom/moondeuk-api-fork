package kr.moondeuk.api.review.api;

import kr.moondeuk.api.review.api.dto.GenerateFromNotionRequest;
import kr.moondeuk.api.review.api.dto.JobResponse;
import kr.moondeuk.api.review.api.dto.StartedJobsResponse;
import kr.moondeuk.api.review.application.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/notion")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public StartedJobsResponse generateFromNotion(@AuthenticationPrincipal Jwt jwt,
                                                  @RequestBody GenerateFromNotionRequest request) {
        return StartedJobsResponse.from(reviewService.startNotionGeneration(
                jwt.getSubject(), request.connectionId(), request.notionPageIds()));
    }

    @GetMapping("/jobs/{jobId}")
    public JobResponse job(@AuthenticationPrincipal Jwt jwt, @PathVariable String jobId) {
        return JobResponse.from(reviewService.getJob(jwt.getSubject(), jobId));
    }
}
