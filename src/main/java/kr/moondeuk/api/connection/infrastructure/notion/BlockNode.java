package kr.moondeuk.api.connection.infrastructure.notion;

import tools.jackson.databind.JsonNode;

import java.util.List;

// 노션 블록 JSON과 미리 수집한 자식 블록들 (child_page/child_database는 하강하지 않으므로 children에 없음)
public record BlockNode(JsonNode json, List<BlockNode> children) {
}
