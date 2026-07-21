package kr.moondeuk.api.review.infrastructure.persistence;

import kr.moondeuk.api.review.domain.QuizFolder;
import kr.moondeuk.api.review.domain.repository.QuizFolderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JpaQuizFolderRepository implements QuizFolderRepository {

    private final QuizFolderJpaRepository jpaRepository;

    @Override
    public QuizFolder save(QuizFolder folder) {
        return jpaRepository.save(folder);
    }

    @Override
    public Optional<QuizFolder> findById(String folderId) {
        return jpaRepository.findById(folderId);
    }
}
