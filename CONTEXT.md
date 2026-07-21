# Moondeuk API

노션 페이지·업로드 파일 같은 학습 소스에서 퀴즈를 만들어 복습하게 해주는 서비스.

## Language

### Review (복습)

**Quiz**:
질문(question)과 정답(answer) 한 쌍으로 이루어진 복습 단위. 질문과 정답은 빈 값이 될 수 없다.

**QuizFolder**:
하나의 소스(source)에서 생성된 퀴즈들의 묶음. 소유자(owner)와 소스 정보를 가지며, 생성 시점에 최소 1개의 유효한 퀴즈를 가져야 한다.
_Avoid_: 퀴즈셋, 문제집

**QuizDraft**:
아직 id도 소속 폴더도 없는, 검증 전의 퀴즈 초안(질문+정답 쌍). LLM 응답을 파싱한 직후의 형태.
_Avoid_: QuizDto, QuizItem

**Source**:
퀴즈의 출처가 되는 원본 콘텐츠. 종류는 SourceType(NOTION, FILE)으로 구분한다.

### Connection (연동)

**NotionConnection**:
회원이 연동한 노션 워크스페이스 하나. 노션 OAuth로 발급받은 access_token과 workspace 정보(workspace_id, workspace_name, bot_id)를 가진다. 범용 Connection 추상화는 쓰지 않는다 — 커넥션이 필요한 소스는 현재 노션뿐이다.
_Avoid_: Connection, SourceConnection, 워크스페이스(테이블/애그리거트 이름으로는)

**NotionPage**:
커넥션이 수집해 캐시한 노션 트리의 노드 하나. object_type(PAGE/DATABASE)으로 구분하며 parent_id로 계층을 이룬다. 퀴즈 소스로 선택할 수 있는 것은 PAGE뿐이고, DATABASE는 구조(폴더) 역할만 한다. 부모를 알 수 없는 노드는 루트로 취급한다. 노션 원본의 캐시일 뿐 원본 데이터가 아니다.
_Avoid_: Page(노션 수식어 없이), Document

**SyncStatus**:
커넥션의 페이지 목록 수집 상태. NEVER_SYNCED / SYNCING / SYNCED / FAILED. 커넥션당 최신 상태 하나만 유지하며, 서버 재기동 시 SYNCING 잔류분은 FAILED로 정리한다. "이번 수집이 실패했다"를 뜻하며, 커넥션 자체의 생사와는 무관하다.
_Avoid_: is_loaded

**ConnectionStatus**:
커넥션 자체의 생사. ACTIVE / REVOKED. 노션 API가 401을 반환하면 REVOKED로 전환되고, 재연동(동일 OAuth 플로우 → upsert)만이 ACTIVE로 되돌린다. 수집 실패(SyncStatus.FAILED)와 혼동하지 말 것 — 전자는 재시도로 풀리고, 후자는 재연동 없이는 영원히 불가.
