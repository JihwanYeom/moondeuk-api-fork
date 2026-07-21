package kr.moondeuk.api.connection.api.dto;

import kr.moondeuk.api.connection.domain.ConnectionStatus;
import kr.moondeuk.api.connection.domain.NotionConnection;
import kr.moondeuk.api.connection.domain.SyncStatus;

import java.time.Instant;

public record ConnectionResponse(
        String connectionId,
        String workspaceId,
        String workspaceName,
        ConnectionStatus status,
        SyncStatus syncStatus,
        Instant lastSyncedAt
) {

    public static ConnectionResponse from(NotionConnection connection) {
        return new ConnectionResponse(
                connection.getId(),
                connection.getWorkspaceId(),
                connection.getWorkspaceName(),
                connection.getStatus(),
                connection.getSyncStatus(),
                connection.getLastSyncedAt());
    }
}
