package kr.moondeuk.api.review.infrastructure.persistence;

import kr.moondeuk.api.review.domain.QuizFolder;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuizFolderJpaRepository extends JpaRepository<QuizFolder, String> {
}
