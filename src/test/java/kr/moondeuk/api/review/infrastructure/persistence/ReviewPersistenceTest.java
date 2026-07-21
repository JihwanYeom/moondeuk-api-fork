package kr.moondeuk.api.review.infrastructure.persistence;

import kr.moondeuk.api.review.domain.Quiz;
import kr.moondeuk.api.review.domain.QuizCommand;
import kr.moondeuk.api.review.domain.QuizFolder;
import kr.moondeuk.api.review.domain.QuizGenerationJob;
import kr.moondeuk.api.review.domain.QuizGenerationStatus;
import kr.moondeuk.api.review.domain.SourceType;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Import({JpaQuizFolderRepository.class, JpaQuizGenerationJobRepository.class})
class ReviewPersistenceTest {

    @Autowired
    JpaQuizFolderRepository folderRepository;

    @Autowired
    JpaQuizGenerationJobRepository jobRepository;

    @Nested
    class 폴더_저장과_조회 {

        @Test
        void 폴더를_저장하면_퀴즈도_함께_저장된다() {
            // given
            QuizFolder folder = QuizFolder.create("owner-1", SourceType.NOTION, "notion-page-1",
                    "스프링 정리", List.of(
                            new QuizCommand("DDD란?", "도메인 주도 설계"),
                            new QuizCommand("TDD란?", "테스트 주도 개발"))).folder();

            // when
            folderRepository.save(folder);

            // then
            Optional<QuizFolder> found = folderRepository.findById(folder.getId());
            assertThat(found).isPresent();
            assertThat(found.get().getQuizzes()).hasSize(2);
            assertThat(found.get().getQuizzes())
                    .extracting(Quiz::getQuestion)
                    .containsExactlyInAnyOrder("DDD란?", "TDD란?");
        }
    }

    @Nested
    class 잡_저장과_정리 {

        @Test
        void 잡을_저장하고_조회한다() {
            // given
            QuizGenerationJob job = QuizGenerationJob.start("member-1", "connection-1", "notion-page-1");

            // when
            jobRepository.save(job);

            // then
            assertThat(jobRepository.findById(job.getId())).isPresent();
        }

        @Test
        void 끝나지_않은_잡을_전부_FAILED로_정리한다() {
            // given
            QuizGenerationJob pending = jobRepository.save(
                    QuizGenerationJob.start("member-1", "connection-1", "page-1"));
            QuizGenerationJob running = QuizGenerationJob.start("member-1", "connection-1", "page-2");
            running.run();
            jobRepository.save(running);
            QuizGenerationJob succeeded = QuizGenerationJob.start("member-1", "connection-1", "page-3");
            succeeded.run();
            succeeded.succeed("folder-1");
            jobRepository.save(succeeded);

            // when
            jobRepository.markAllUnfinishedAsFailed();

            // then
            assertThat(jobRepository.findById(pending.getId()).orElseThrow().getStatus())
                    .isEqualTo(QuizGenerationStatus.FAILED);
            assertThat(jobRepository.findById(running.getId()).orElseThrow().getStatus())
                    .isEqualTo(QuizGenerationStatus.FAILED);
            assertThat(jobRepository.findById(succeeded.getId()).orElseThrow().getStatus())
                    .isEqualTo(QuizGenerationStatus.SUCCEEDED);
        }
    }
}
