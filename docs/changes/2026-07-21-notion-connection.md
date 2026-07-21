# 노션 워크스페이스 연동 + 노션 페이지 퀴즈 생성

## 무엇을

노션 워크스페이스를 연동하고, 캐시된 페이지 트리에서 페이지를 골라 비동기로 퀴즈를 생성하는 기능을 구현했다.

- `GET /api/connections` — 연동 워크스페이스 목록 (status/syncStatus/lastSyncedAt 포함)
- `GET /api/connections/notion/authorize-url` — 노션 인가 URL 발급 (일회용 state를 DB 행으로 저장, TTL 10분)
- `GET /api/connections/notion/callback` — 노션 redirect 수신 (permitAll, 항상 302 → `moondeuk://connections/notion?status=…` 딥링크)
- `POST /api/connections/{id}/sync` — 수동 재동기화 (202, SYNCING 중이면 409)
- `GET /api/connections/{id}/pages` — 캐시된 페이지 목록, **2계층만**(루트 + 직계 자식). REVOKED여도 조회 허용
- `GET /api/connections/{id}/pages/search?query=` — 노션 `/v1/search` **실시간 프록시** (평탄 목록, ACTIVE 필수)
- `POST /api/reviews/notion` — 노션 페이지(복수)로 퀴즈 생성 시작. **페이지당 잡 1개** 생성 후 202 + jobId 목록
- `GET /api/reviews/jobs/{jobId}` — 잡 폴링 (status/progress/folderId/errorMessage)

새 도메인: `NotionConnection`(ACTIVE/REVOKED + NEVER_SYNCED/SYNCING/SYNCED/FAILED), `NotionPage`(캐시 노드, parent_id는 노션 원본 id 문자열), `NotionOauthState`(일회용), `QuizGenerationJob`(PENDING/RUNNING/SUCCEEDED/FAILED, 진행률 0→30→50→80→100). 기존 범용 `Connection` 뼈대는 삭제. `QuizFolder`·`Quiz`는 JPA 엔티티화(도메인 로직 불변, 기존 테스트 무수정 통과).

인프라 최초 도입: `RestClient`(노션 API), `@EnableAsync` 비동기 실행, `S3ContentWriter`(마크다운 업로드), `@AuthenticationPrincipal Jwt` 컨트롤러 패턴.

## 어떻게

- **OAuth 백엔드 콜백**: state는 JwtEncoder 서명 대신 **DB 일회용 행**(consume=조회+삭제). 콜백은 브라우저 상대라 예외를 body로 내보내지 않고 항상 302 (`invalid_state`/`notion_error`/`denied` 사유). 커넥션은 `UNIQUE(member_id, workspace_id)` upsert — 재연동 시 토큰 교체 + ACTIVE 복귀.
- **페이지 수집**: 연동 직후 자동 + 수동 202. `markSyncing`은 **조건부 UPDATE(반환 행 수)**로 중복 수집 레이스를 DB에서 차단. 재동기화는 `replaceAllForConnection`(한 트랜잭션 delete+insert) 전체 교체. 서버 재기동 시 `SyncRecoveryRunner`가 SYNCING 잔류·미완료 잡을 FAILED로 정리.
- **노션 2025-09-03 파싱**: `object=="page"`는 parent가 `data_source_id`면 함께 오는 `database_id`를 부모로. `object=="data_source"`는 **소속 database_id 하나로 dedupe**해 DATABASE 노드로 저장하고, 부모는 `GET /v1/databases/{id}`로 1콜 조회. 블록 추출은 `child_page`/`child_database` 미하강 재귀 → `NotionBlockMarkdownConverter`(순수 클래스)로 마크다운 변환.
- **노션 401 처리**: 수집·검색·생성 어디서든 401 감지 시 커넥션 REVOKED 전환(SyncStatus.FAILED와 별개 개념). 검색은 `@Transactional(noRollbackFor=ConnectionRevokedException)` — 409를 던지면서도 REVOKED 저장이 롤백되지 않게 (통합 테스트로 잡은 버그).
- **퀴즈 생성 파이프라인**: 잡 실행 = 캐시 제목 조회 → `fetchPageMarkdown`(30%) → S3 업로드 `notion/{memberId}/{uuid}.md`(50%) → `LlmClient`(80%, `SdkBedrockLlmClient`가 URL 확장자로 MD/TXT/PDF 포맷 추론) → `QuizFolder.create`(100%). 단계별 잡 저장은 각각 짧은 트랜잭션 — 장시간 HTTP 호출이 있어 전체를 한 트랜잭션으로 묶지 않음. 한 페이지 실패는 그 잡만 FAILED.
- **비동기**: `@EnableAsync`만(커스텀 풀 없음). 마킹(동기)과 실행(`@Async`)을 분리하고 호출자가 이어 부르는 구조로 self-invocation 회피. 검증(404→403→409→400→404)은 잡 생성 전 원자적으로 수행.
- **Jackson 3**: Boot 4의 메시지 컨버터는 `tools.jackson`이라 노션 클라이언트·컨버터는 `tools.jackson.databind.JsonNode` 사용 (`com.fasterxml` JsonNode는 역직렬화 불가).
- 테스트 전체 177개(기존 포함) 통과: 도메인 단위 + `@DataJpaTest`(조건부 UPDATE·전체 교체·consume 일회성) + 인메모리 페이크 서비스 테스트 + 가짜 노션 `HttpServer` 클라이언트 테스트 + `@SpringBootTest` 통합 2본(JWKS 로그인 헬퍼 재사용, `AsyncConfigurer`로 SyncTaskExecutor 주입해 비동기 결정성 확보 — `@Nested`에서는 `@TestConfiguration` 자동 감지가 안 돼 `@Import` 필요, LlmClient·S3는 페이크 빈).

## 왜

- 페이지 목록을 캐시로 두는 이유: 노션 search는 느리고 rate limit이 있어 목록 UI마다 실시간 호출이 부적합. 검색만 실시간 프록시(갓 공유된 페이지 대응)로 절충.
- state를 DB 행으로 두는 이유: 기존 JwtEncoder로 서명하면 액세스 토큰으로 오용될 수 있음.
- 페이지당 잡 1개: `quiz_generation_job`이 source_reference·folder_id를 단수로 가지므로. 부분 실패 격리도 자연히 얻음.
- parent_id를 노션 id 문자열로 저장: 전체 교체 시 row UUID가 매번 바뀌어도 트리가 안정적.

## 배포 체크리스트

- DDL (6테이블 신규): `notion_connection`(UNIQUE member_id+workspace_id), `notion_page`(idx: connection_id / connection_id+parent_id), `notion_oauth_state`, `quiz_folder`, `quiz`(question/answer TEXT), `quiz_generation_job`. VARCHAR(36) UUID PK, 상태류 VARCHAR(20), title/name VARCHAR(1024)

```sql
CREATE TABLE notion_connection (
    connection_id  VARCHAR(36) PRIMARY KEY,
    member_id      VARCHAR(36)  NOT NULL,
    workspace_id   VARCHAR(255) NOT NULL,
    workspace_name VARCHAR(255) NOT NULL,
    bot_id         VARCHAR(255) NOT NULL,
    access_token   VARCHAR(255) NOT NULL,
    status         VARCHAR(20)  NOT NULL,
    sync_status    VARCHAR(20)  NOT NULL,
    last_synced_at TIMESTAMP    NULL,
    created_at     TIMESTAMP    NOT NULL,
    CONSTRAINT uk_notion_connection UNIQUE (member_id, workspace_id)
);

CREATE TABLE notion_page (
    notion_page_row_id VARCHAR(36)   PRIMARY KEY,
    connection_id      VARCHAR(36)   NOT NULL,
    notion_page_id     VARCHAR(255)  NOT NULL,
    parent_id          VARCHAR(255)  NULL,
    object_type        VARCHAR(20)   NOT NULL,
    title              VARCHAR(1024) NOT NULL,
    created_at         TIMESTAMP     NOT NULL,
    INDEX idx_notion_page_connection (connection_id),
    INDEX idx_notion_page_parent (connection_id, parent_id)
);

CREATE TABLE notion_oauth_state (
    state      VARCHAR(36) PRIMARY KEY,
    member_id  VARCHAR(36) NOT NULL,
    expires_at TIMESTAMP   NOT NULL
);

CREATE TABLE quiz_folder (
    folder_id   VARCHAR(36)   PRIMARY KEY,
    owner_id    VARCHAR(36)   NOT NULL,
    source_type VARCHAR(20)   NOT NULL,
    source_id   VARCHAR(255)  NOT NULL,
    name        VARCHAR(1024) NOT NULL,
    active      BOOLEAN       NOT NULL,
    created_at  TIMESTAMP     NOT NULL,
    updated_at  TIMESTAMP     NOT NULL
);

CREATE TABLE quiz (
    quiz_id    VARCHAR(36) PRIMARY KEY,
    folder_id  VARCHAR(36) NULL,
    question   TEXT        NOT NULL,
    answer     TEXT        NOT NULL,
    active     BOOLEAN     NOT NULL,
    created_at TIMESTAMP   NOT NULL,
    updated_at TIMESTAMP   NOT NULL
);

CREATE TABLE quiz_generation_job (
    job_id           VARCHAR(36)   PRIMARY KEY,
    member_id        VARCHAR(36)   NOT NULL,
    connection_id    VARCHAR(36)   NOT NULL,
    source_reference VARCHAR(255)  NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    progress         INT           NOT NULL,
    folder_id        VARCHAR(36)   NULL,
    error_message    VARCHAR(1024) NULL,
    created_at       TIMESTAMP     NOT NULL
);
```

- 환경변수: `NOTION_CLIENT_ID`, `NOTION_CLIENT_SECRET`, `NOTION_REDIRECT_URI`(노션 integration에 등록한 URI와 정확히 일치), `S3_BUCKET`
- 노션 integration을 **Public으로 전환** + redirect URI 등록
- 앱은 `moondeuk://connections/notion` 딥링크 처리 필요 (`?status=success&connectionId=…` / `?status=error&reason=invalid_state|notion_error|denied`) — 계약이 다르면 `app.connection.notion.app-callback-url`만 수정
- 토큰 암호화·연동 해제 API·ADR은 범위 외 (후속)
