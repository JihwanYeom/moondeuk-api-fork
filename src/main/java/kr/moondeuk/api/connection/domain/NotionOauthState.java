package kr.moondeuk.api.connection.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Duration;
import java.time.Instant;
import java.util.UUID;

// 일회용 OAuth state. JwtEncoder로 서명하면 액세스 토큰으로 오용될 수 있어 DB 행으로 관리한다.
@Entity
@Table(name = "notion_oauth_state")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotionOauthState {

    @Id
    @Column(name = "state")
    private String state;

    @Column(name = "member_id", nullable = false)
    private String memberId;

    @Column(name = "expires_at", nullable = false)
    private Instant expiresAt;

    public static NotionOauthState issue(String memberId, Duration ttl) {
        NotionOauthState oauthState = new NotionOauthState();
        oauthState.state = UUID.randomUUID().toString();
        oauthState.memberId = memberId;
        oauthState.expiresAt = Instant.now().plus(ttl);
        return oauthState;
    }

    public boolean isExpired() {
        return expiresAt.isBefore(Instant.now());
    }
}
