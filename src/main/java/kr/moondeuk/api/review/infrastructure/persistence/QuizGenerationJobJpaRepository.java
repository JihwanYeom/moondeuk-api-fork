package kr.moondeuk.api.review.infrastructure.persistence;

import kr.moondeuk.api.review.domain.QuizGenerationJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface QuizGenerationJobJpaRepository extends JpaRepository<QuizGenerationJob, String> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            UPDATE QuizGenerationJob j
            SET j.status = kr.moondeuk.api.review.domain.QuizGenerationStatus.FAILED,
                j.errorMessage = '서버가 재시작되어 작업이 중단되었습니다.'
            WHERE j.status IN (kr.moondeuk.api.review.domain.QuizGenerationStatus.PENDING,
                               kr.moondeuk.api.review.domain.QuizGenerationStatus.RUNNING)
            """)
    int markAllUnfinishedAsFailed();
}
