package kr.moondeuk.api.shared.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

// Boot 자동 구성 executor(applicationTaskExecutor)를 그대로 쓴다 — 커스텀 풀 없음
@Configuration
@EnableAsync
public class AsyncConfig {
}
