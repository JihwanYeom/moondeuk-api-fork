package kr.moondeuk.api.connection.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

// 노션 원본의 캐시일 뿐 원본 데이터가 아니다. parent_id는 노션 page id 문자열(row UUID 아님).
@Entity
@Table(name = "notion_page", indexes = {
        @Index(name = "idx_notion_page_connection", columnList = "connection_id"),
        @Index(name = "idx_notion_page_parent", columnList = "connection_id, parent_id")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotionPage {

    @Id
    @Column(name = "notion_page_row_id")
    private String id;

    @Column(name = "connection_id", nullable = false)
    private String connectionId;

    @Column(name = "notion_page_id", nullable = false)
    private String notionPageId;

    @Column(name = "parent_id")
    private String parentId;

    @Enumerated(EnumType.STRING)
    @Column(name = "object_type", nullable = false)
    private NotionObjectType objectType;

    @Column(nullable = false, length = 1024)
    private String title;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public static NotionPage of(String connectionId, String notionPageId, String parentId,
                                NotionObjectType objectType, String title) {
        NotionPage page = new NotionPage();
        page.id = UUID.randomUUID().toString();
        page.connectionId = connectionId;
        page.notionPageId = notionPageId;
        page.parentId = parentId;
        page.objectType = objectType;
        page.title = title;
        page.createdAt = Instant.now();
        return page;
    }

    public boolean isRoot() {
        return parentId == null;
    }
}
