package kr.moondeuk.api.connection.domain;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class NotionOauthStateTest {

    @Nested
    class state_발급 {

        @Test
        void 회원식별자와_TTL로_일회용_state를_발급한다() {
            // given
            Instant before = Instant.now();

            // when
            NotionOauthState state = NotionOauthState.issue("member-1", Duration.ofMinutes(10));

            // then
            assertThat(state.getState()).isNotBlank();
            assertThat(state.getMemberId()).isEqualTo("member-1");
            assertThat(state.getExpiresAt()).isAfterOrEqualTo(before.plus(Duration.ofMinutes(10)));
        }

        @Test
        void 발급할_때마다_다른_state_값이_나온다() {
            // when
            NotionOauthState first = NotionOauthState.issue("member-1", Duration.ofMinutes(10));
            NotionOauthState second = NotionOauthState.issue("member-1", Duration.ofMinutes(10));

            // then
            assertThat(first.getState()).isNotEqualTo(second.getState());
        }
    }

    @Nested
    class 만료_판정 {

        @Test
        void 만료시각이_지났으면_만료된_state다() {
            // given
            NotionOauthState state = NotionOauthState.issue("member-1", Duration.ofMinutes(-1));

            // when & then
            assertThat(state.isExpired()).isTrue();
        }

        @Test
        void 만료시각_전이면_유효한_state다() {
            // given
            NotionOauthState state = NotionOauthState.issue("member-1", Duration.ofMinutes(10));

            // when & then
            assertThat(state.isExpired()).isFalse();
        }
    }
}
