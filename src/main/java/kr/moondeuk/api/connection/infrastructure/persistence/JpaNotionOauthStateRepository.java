package kr.moondeuk.api.connection.infrastructure.persistence;

import kr.moondeuk.api.connection.domain.NotionOauthState;
import kr.moondeuk.api.connection.domain.repository.NotionOauthStateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class JpaNotionOauthStateRepository implements NotionOauthStateRepository {

    private final NotionOauthStateJpaRepository jpaRepository;

    @Override
    public NotionOauthState save(NotionOauthState state) {
        return jpaRepository.save(state);
    }

    @Override
    @Transactional
    public Optional<NotionOauthState> consume(String state) {
        Optional<NotionOauthState> found = jpaRepository.findById(state);
        found.ifPresent(jpaRepository::delete);
        return found;
    }

    @Override
    @Transactional
    public void deleteAllExpired(Instant now) {
        jpaRepository.deleteAllByExpiresAtBefore(now);
    }
}
