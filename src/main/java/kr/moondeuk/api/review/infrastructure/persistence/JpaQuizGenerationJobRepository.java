package kr.moondeuk.api.review.infrastructure.persistence;

import kr.moondeuk.api.review.domain.QuizGenerationJob;
import kr.moondeuk.api.review.domain.repository.QuizGenerationJobRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JpaQuizGenerationJobRepository implements QuizGenerationJobRepository {

    private final QuizGenerationJobJpaRepository jpaRepository;

    @Override
    public QuizGenerationJob save(QuizGenerationJob job) {
        return jpaRepository.save(job);
    }

    @Override
    public Optional<QuizGenerationJob> findById(String jobId) {
        return jpaRepository.findById(jobId);
    }

    @Override
    @Transactional
    public int markAllUnfinishedAsFailed() {
        return jpaRepository.markAllUnfinishedAsFailed();
    }
}
