# 문득 (Moondeuk) API 서버

학습 자료를 올리면 AI가 퀴즈를 만들고, 잠금화면에서 바로 풀 수 있는 자동 복습 서비스 문득의 백엔드입니다.
Google Play·App Store에 출시되어 운영 중입니다. ([moondeuk.kr](https://moondeuk.kr))

> 문득 백엔드 API 레포지토리의 사본입니다.

## 기술 스택

Java 21, Spring Boot 4.1, Spring Data JPA, Spring AI, MySQL, AWS ECS Fargate·RDS·S3·SQS·Bedrock, GitHub Actions, k6, Prometheus, Grafana

## 주요 코드

| 주제 | 위치 |
|---|---|
| 퀴즈 생성 파이프라인 (큐 단계별 워커) | `review/generation/queue/application/` |
| 큐 공정성: 작업마다 메시지를 1개씩만 발행해 번갈아 처리 | `review/generation/queue/application/FairReleaser.java` |
| 단계별 생성 (개념 추출 → 필터 → 생성) | `review/generation/application/staged/` |
| 회전된 스캔 페이지 보정 | `review/generation/application/rotation/` |
| AI 동시 호출 제한 | `review/generation/infrastructure/ai/LlmConcurrencyLimiter.java` |
| 구독·크레딧 차감과 실패 시 환불 | `billing/application/GenerationBillingService.java`, `credit/application/CreditService.java` |
| 부하테스트 시드와 k6 시나리오 | `loadtest/` |

