package kr.moondeuk.api.connection.api.dto;

import kr.moondeuk.api.connection.application.dto.NotionPageListing;
import kr.moondeuk.api.connection.domain.SyncStatus;

import java.time.Instant;
import java.util.List;

public record PageListResponse(SyncStatus syncStatus, Instant lastSyncedAt, List<PageResponse> pages) {

    public static PageListResponse from(NotionPageListing listing) {
        return new PageListResponse(
                listing.syncStatus(),
                listing.lastSyncedAt(),
                listing.pages().stream().map(PageResponse::from).toList());
    }
}
