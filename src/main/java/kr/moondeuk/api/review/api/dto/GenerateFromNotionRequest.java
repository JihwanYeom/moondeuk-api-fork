package kr.moondeuk.api.review.api.dto;

import java.util.List;

public record GenerateFromNotionRequest(String connectionId, List<String> notionPageIds) {
}
