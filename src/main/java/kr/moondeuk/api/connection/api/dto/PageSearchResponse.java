package kr.moondeuk.api.connection.api.dto;

import kr.moondeuk.api.connection.infrastructure.notion.NotionPageNode;

import java.util.List;

public record PageSearchResponse(List<PageResponse> pages) {

    public static PageSearchResponse from(List<NotionPageNode> nodes) {
        return new PageSearchResponse(nodes.stream().map(PageResponse::from).toList());
    }
}
