package kr.moondeuk.api.connection.infrastructure.persistence;

import kr.moondeuk.api.connection.domain.NotionPage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface NotionPageJpaRepository extends JpaRepository<NotionPage, String> {

    List<NotionPage> findAllByConnectionId(String connectionId);

    Optional<NotionPage> findByConnectionIdAndNotionPageId(String connectionId, String notionPageId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM NotionPage p WHERE p.connectionId = :connectionId")
    void deleteAllByConnectionId(@Param("connectionId") String connectionId);
}
