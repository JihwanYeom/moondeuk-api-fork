package kr.moondeuk.api.review.infrastructure.ai;

import kr.moondeuk.api.review.domain.QuizCommand;

import java.util.List;

public interface LlmClient {
    List<QuizCommand> generateQuizCommands(String documentUrl, String query);
}
