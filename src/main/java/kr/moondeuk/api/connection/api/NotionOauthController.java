package kr.moondeuk.api.connection.api;

import kr.moondeuk.api.connection.api.dto.AuthorizeUrlResponse;
import kr.moondeuk.api.connection.application.NotionOauthService;
import kr.moondeuk.api.connection.application.NotionPageSyncService;
import kr.moondeuk.api.connection.exception.InvalidOauthStateException;
import kr.moondeuk.api.connection.infrastructure.notion.NotionProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;

@Slf4j
@RestController
@RequestMapping("/api/connections/notion")
@RequiredArgsConstructor
public class NotionOauthController {

    private final NotionOauthService oauthService;
    private final NotionPageSyncService syncService;
    private final NotionProperties properties;

    @GetMapping("/authorize-url")
    public AuthorizeUrlResponse authorizeUrl(@AuthenticationPrincipal Jwt jwt) {
        return new AuthorizeUrlResponse(oauthService.buildAuthorizeUrl(jwt.getSubject()));
    }

    // 브라우저 상대라 항상 302 — 예외를 절대 body로 내보내지 않는다 (GlobalExceptionHandler로 흘리지 말 것)
    @GetMapping("/callback")
    public ResponseEntity<Void> callback(@RequestParam(required = false) String code,
                                         @RequestParam(required = false) String state,
                                         @RequestParam(required = false) String error) {
        if (error != null || code == null || state == null) {
            return redirect("status=error&reason=denied");
        }

        String connectionId;
        try {
            connectionId = oauthService.handleCallback(code, state);
        } catch (InvalidOauthStateException e) {
            return redirect("status=error&reason=invalid_state");
        } catch (Exception e) {
            log.error("노션 콜백 처리에 실패했습니다.", e);
            return redirect("status=error&reason=notion_error");
        }

        // upsert 트랜잭션 커밋 후 비동기 수집 시작
        if (syncService.tryMarkSyncing(connectionId)) {
            syncService.syncAsync(connectionId);
        }
        return redirect("status=success&connectionId=" + connectionId);
    }

    private ResponseEntity<Void> redirect(String query) {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(properties.appCallbackUrl() + "?" + query))
                .build();
    }
}
