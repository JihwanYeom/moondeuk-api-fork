package kr.moondeuk.api.connection.infrastructure.persistence;

import kr.moondeuk.api.connection.domain.NotionOauthState;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface NotionOauthStateJpaRepository extends JpaRepository<NotionOauthState, String> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM NotionOauthState s WHERE s.expiresAt < :now")
    void deleteAllByExpiresAtBefore(@Param("now") Instant now);
}
