package kr.moondeuk.api.connection.api.dto;

import kr.moondeuk.api.connection.domain.NotionObjectType;
import kr.moondeuk.api.connection.domain.NotionPage;
import kr.moondeuk.api.connection.infrastructure.notion.NotionPageNode;

// id·parentId는 노션 원본 id 문자열 — 앱이 이 id를 그대로 퀴즈 생성 API에 보낸다
public record PageResponse(String id, String parentId, NotionObjectType objectType, String title) {

    public static PageResponse from(NotionPage page) {
        return new PageResponse(page.getNotionPageId(), page.getParentId(),
                page.getObjectType(), page.getTitle());
    }

    public static PageResponse from(NotionPageNode node) {
        return new PageResponse(node.notionPageId(), node.parentId(),
                node.objectType(), node.title());
    }
}
