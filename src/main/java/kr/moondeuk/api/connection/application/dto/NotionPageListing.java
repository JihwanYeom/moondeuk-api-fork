package kr.moondeuk.api.connection.application.dto;

import kr.moondeuk.api.connection.domain.NotionPage;
import kr.moondeuk.api.connection.domain.SyncStatus;

import java.time.Instant;
import java.util.List;

public record NotionPageListing(SyncStatus syncStatus, Instant lastSyncedAt, List<NotionPage> pages) {
}
