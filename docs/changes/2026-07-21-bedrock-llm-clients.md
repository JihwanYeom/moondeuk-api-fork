# 2026-07-21 Bedrock LLM 클라이언트 2종 구현 + 프롬프트 외부화

## 무엇을 (What)

### 신규 파일
| 파일 | 역할 |
|---|---|
| `review/infrastructure/ai/bedrock/SpringAiBedrockLlmClient.java` | 방식 1: Spring AI ChatClient 기반 구현. 빈 이름 `springAiBedrockLlmClient` |
| `review/infrastructure/ai/bedrock/SdkBedrockLlmClient.java` | 방식 2: AWS SDK Converse API 직접 호출 구현. 빈 이름 `sdkBedrockLlmClient` |
| `review/infrastructure/ai/bedrock/BedrockConfig.java` | `S3Presigner`, `S3Utilities`, `BedrockRuntimeClient` 빈 정의 (리포 최초의 `@Configuration`) |
| `review/infrastructure/ai/QuizPromptProvider.java` | classpath 프롬프트 템플릿 로드 + `{query}` 변수 렌더링. 두 구현체가 공유 |
| `resources/prompts/quiz-system.st` | 시스템 프롬프트 (퀴즈 생성기 역할 정의) |
| `resources/prompts/quiz-user.st` | 유저 프롬프트 템플릿 (`{query}` 변수 포함) |

### 수정 파일
- `review/infrastructure/ai/LlmClient.java` — `generateQuizCommands()` → `generateQuizCommands(String documentUrl, String query)`로 시그니처 변경
- `build.gradle` — `software.amazon.awssdk:bedrockruntime` 의존성 추가 (버전은 기존 AWS BOM 관리)
- `application.properties` (main/test) — Bedrock 리전·모델 설정, `spring.ai.model.chat=bedrock-converse` 추가
- `review/application/ReviewService.java` — 빈 본문이 컴파일 에러라 `return null;` 스텁 추가 (구현은 추후)

### 삭제 파일
- `review/infrastructure/ai/bedrock/BedrockLlmClient.java` — 프롬프트가 하드코딩된 임시본. `SpringAiBedrockLlmClient`로 대체됨

## 어떻게 (How)

### 방식 1 — SpringAiBedrockLlmClient
1. `documentUrl`(s3://…)을 `S3Utilities.parseUri()`로 bucket/key 분해 (기존 `PrivateS3ContentReader` 패턴 재사용)
2. `S3Presigner`로 10분짜리 presigned HTTPS URL 생성
3. Spring AI `Media`(DOC_PDF)로 URL 첨부 → Spring AI가 다운로드해 Converse 요청에 바이트로 첨부
4. `.entity(ParameterizedTypeReference<List<QuizCommand>>)`로 JSON 스키마 지시 + 역직렬화 자동 처리

### 방식 2 — SdkBedrockLlmClient
1. `DocumentSource.fromS3Location(uri)`로 S3 참조만 전달 → Bedrock이 S3에서 직접 읽음 (앱 트래픽 없음)
2. quizzes 배열 JSON 스키마를 `submit_quizzes` tool로 정의하고 `ToolChoice.fromTool`로 호출 강제 → 응답 형식이 API 레벨에서 보장됨
3. 응답의 `toolUse().input()`(SDK `Document`)을 `unwrap()` 후 Jackson으로 `List<QuizCommand>` 변환
4. tool 응답 부재 시 `NoValidQuizException`, 파싱 실패 시 `QuizJsonParseException` (기존 예외 재사용)

### 프롬프트 외부화
- `resources/prompts/*.st` 텍스트 파일 → `QuizPromptProvider`가 `@Value("classpath:…") Resource`로 로드
- 유저 프롬프트는 Spring AI `PromptTemplate`로 `{query}` 치환 (query가 비면 "없음")

## 왜 (Why)

- **두 방식 병행**: s3Location은 Nova 계열 모델 위주 지원(Claude 미지원 가능성)이라 모델 선택 폭을 유지하기 위해 두 구현을 모두 빈으로 등록. 어떤 빈을 쓸지는 사용자 파일 입력에 따라 선택하는 로직에서 추후 결정
- **프롬프트 외부화**: 코드 수정·재컴파일 없이 프롬프트를 관리하고, 두 구현체 간 프롬프트 중복을 제거하기 위함
- **`spring.ai.model.chat=bedrock-converse`**: Bedrock Converse와 OpenAI 스타터가 둘 다 classpath에 있어 `ChatClient.Builder` 자동구성이 모호해지는 것을 방지
- **`ObjectMapper` 직접 생성**: Spring Boot 4는 Jackson 3(`tools.jackson`)를 자동 구성해 `com.fasterxml` `ObjectMapper` 빈이 없음. 기존 `JacksonQuizDraftParser`와 동일하게 필드에서 직접 생성

## 검증
- `./gradlew build` — 컴파일 및 테스트 19개 전부 통과
- 실제 Bedrock 호출 검증은 AWS 자격증명·버킷·모델 액세스 준비 후 수동 테스트 필요

## 남은 작업
- `ReviewService.generateReview()` 구현 (파일 입력에 따른 LlmClient 빈 선택 포함)
- `PrivateS3ContentReader` 빈 등록 및 `S3Client` 빈 정의
- OpenAI 구현체 (`ai/openai/` 폴더 비어 있음)
