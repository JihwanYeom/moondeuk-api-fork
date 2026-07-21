package kr.moondeuk.api.connection.infrastructure.notion;

import kr.moondeuk.api.connection.domain.NotionObjectType;

// 노션 search 응답을 캐시 저장용으로 정규화한 노드. id는 노션 원본 id(DATABASE는 container database id)
public record NotionPageNode(String notionPageId, String parentId, NotionObjectType objectType, String title) {
}
