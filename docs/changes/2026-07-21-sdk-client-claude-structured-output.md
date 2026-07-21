# 2026-07-21 SdkBedrockLlmClient를 Claude 4.5 + 네이티브 구조화 출력으로 전환

## 무엇을 (What)

### 수정 파일
- `review/infrastructure/ai/bedrock/SdkBedrockLlmClient.java` — s3Location 문서 참조 + tool 강제 트릭 제거, S3 바이트 다운로드 + `outputConfig` 네이티브 구조화 출력으로 교체
- `review/infrastructure/ai/bedrock/BedrockConfig.java` — `S3Client`, `S3ContentReader`(→ `PrivateS3ContentReader`) 빈 추가
- `application.properties` (main/test) — `app.ai.bedrock.sdk.model-id`: `amazon.nova-pro-v1:0` → `us.anthropic.claude-sonnet-4-5-20250929-v1:0`

## 어떻게 (How)

1. **문서 전달**: `S3ContentReader.download(documentUrl)`로 PDF 바이트를 앱이 내려받아 `DocumentSource.fromBytes()`로 첨부 (기존 `DocumentSource.fromS3Location()` 대체)
2. **구조화 출력**: `ConverseRequest.outputConfig().textFormat(JSON_SCHEMA)`에 `{quizzes: [{question, answer}]}` JSON 스키마를 문자열로 전달 → constrained decoding으로 응답이 스키마를 어길 수 없음. 기존 `submit_quizzes` tool 정의(40줄 `Document.mapBuilder()` 체인)와 `ToolChoice.fromTool` 강제 삭제
3. **응답 추출**: `toolUse().input()` 언랩 대신 첫 텍스트 블록을 Jackson `readValue`로 바로 파싱. 예외 체계는 유지 (`NoValidQuizException` / `QuizJsonParseException`)
4. **모델 ID**: us-east-1은 Sonnet 4.5 in-region 미제공이라 Geo 추론 프로파일(`us.` 접두사) 사용

## 왜 (Why)

- **Claude는 s3Location 미지원 확정**: AWS Converse 기능 표에서 "Amazon S3 links for multimedia"는 Nova Premier/Pro/Lite만 Yes, Claude 전 세대(3.x/4/4.5) No로 확인. "Claude + s3Location" 조합이 불가능하므로 둘 중 택일이 필요했음
- **구조화 출력 우선 선택**: tool 강제 트릭보다 형식 보장이 강하고(API 레벨 constrained decoding), 스키마를 JSON 문자열로 관리해 코드가 대폭 단순해짐. Bedrock 구조화 출력은 2026-02 GA, Claude 4.5 계열+ 지원 (Sonnet 4.5 모델 카드에서 확인)
- **트레이드오프**: s3Location의 "앱 트래픽 없음" 이점 포기 — PDF가 S3 → 앱 → Bedrock 경로로 전송됨. Converse 요청 크기 제한에 걸리는 대용량 PDF는 추후 고려 필요
- **부수 효과**: 방식 1/방식 2의 차이가 "모델 호환성 vs 트래픽"에서 "프롬프트 기반 `.entity()` vs 네이티브 constrained decoding"으로 재정의됨. 남은 작업이던 `S3Client` 빈 정의·`PrivateS3ContentReader` 빈 등록도 이번에 해소

## 검증
- `./gradlew build` — 컴파일 및 테스트 전부 통과
- 실제 Bedrock 호출 검증은 AWS 자격증명·Sonnet 4.5 모델 액세스 준비 후 수동 테스트 필요
