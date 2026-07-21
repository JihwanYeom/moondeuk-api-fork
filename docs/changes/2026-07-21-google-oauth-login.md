# 구글 OAuth 로그인 (모바일 토큰 릴레이)

## 무엇을

스마트폰 앱용 구글 로그인 API를 구현했다.

- `POST /api/auth/google` — 앱이 Google Sign-In SDK로 받은 ID 토큰을 보내면 검증 후 자체 토큰 쌍 발급 (첫 로그인 = 자동 가입)
- `POST /api/auth/refresh` — 리프레시 토큰 회전 (1회용, 재사용 시 401)
- `POST /api/auth/logout` — 리프레시 토큰 폐기 (멱등, 204)
- 그 외 모든 경로는 `Authorization: Bearer <액세스 토큰>` 필요 (리소스 서버)

새 클래스: `AuthController`, `AuthService`, `IdTokenVerifier`/`GoogleIdTokenVerifier`, `TokenService`, `SecurityConfig`, `AuthProperties`, `GlobalExceptionHandler`(첫 advice), `RefreshToken` 엔티티, `Member` 엔티티화 + 리포지토리(도메인 인터페이스 + JPA 어댑터), `EmailConverter`.

## 어떻게

- **리다이렉트 없는 토큰 릴레이**: 서버는 구글과 OAuth 협상을 하지 않는다. 구글 JWKS 공개키로 ID 토큰을 **로컬 검증**(서명·exp·iss·aud·`email_verified`)하고, `(provider, external_subject)` 유니크 키로 회원을 find-or-create 한다. 클라이언트 시크릿 불필요. `oauth2-client` 스타터를 `oauth2-resource-server`로 교체했다.
- **액세스 토큰**: RS256 자체 서명 JWT, `sub`=memberId, TTL 15분(`app.auth.access-token-ttl`). 키는 환경변수로 주입한 PEM/base64 (부팅 시 생성하면 재시작·다중 인스턴스에서 토큰이 무효화되므로).
- **리프레시 토큰**: 32바이트 SecureRandom → base64url 원문은 앱(Keychain/Keystore)만 보관, DB에는 **SHA-256 해시만** 저장(유출 대비). 회전은 삭제+재발급을 한 트랜잭션으로 처리해 재사용을 차단. TTL 14일.
- **확장 지점**: `IdTokenVerifier` 인터페이스(application)에 구현체(infrastructure)를 추가하면 Apple 로그인이 로그인 코드 수정 없이 붙는다 (`AuthService`가 프로바이더→검증기 맵으로 디스패치).
- 테스트: 도메인/서비스 단위 테스트 + `@DataJpaTest` + 로컬 JWKS HTTP 서버로 실제 서명 검증 경로를 태우는 `@SpringBootTest` 통합 테스트 (총 61개 전부 통과).

## 왜

- 모바일 앱은 리다이렉트 `oauth2Login()` 플로우(웹뷰 왕복, 쿠키 세션)가 부적합하다. SDK가 네이티브 UI로 ID 토큰을 받아오므로 서버는 검증만 하면 된다.
- 장기 JWT 대신 **회전형 리프레시 토큰**: 탈취돼도 1회 사용 후 무효화되고, 서버가 폐기(로그아웃)할 수 있다.
- 이전 구현(아티팩트 "moondeuk 구글 로그인 흐름")의 보안 디테일(해시 저장, SecureRandom, email_verified, 원자적 회전)과 신규 설계의 프로바이더 확장 구조를 합친 최종안.

## 배포 체크리스트

- DDL: `member`, `refresh_token` 테이블 생성
- 환경변수: `GOOGLE_WEB_CLIENT_ID`(앱이 `serverClientId`로 쓰는 웹 클라이언트 ID), `AUTH_JWT_PRIVATE_KEY`, `AUTH_JWT_PUBLIC_KEY`(RSA 2048, PEM 또는 base64 DER)
