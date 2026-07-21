package kr.moondeuk.api.review.infrastructure;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kr.moondeuk.api.review.application.QuizCommandParser;
import kr.moondeuk.api.review.domain.QuizCommand;
import kr.moondeuk.api.review.exception.QuizJsonParseException;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class JacksonQuizDraftParser implements QuizCommandParser {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<QuizCommand> parse(String json) {
        try {
            JsonNode root = objectMapper.readTree(stripCodeFence(json));
            List<QuizCommand> drafts = new ArrayList<>();
            for (JsonNode quiz : root.get("quizzes")) {
                drafts.add(new QuizCommand(
                        quiz.get("question").asText(),
                        quiz.get("answer").asText()
                ));
            }
            return drafts;
        } catch (Exception e) {
            throw new QuizJsonParseException(e);
        }
    }

    private String stripCodeFence(String text) {
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            trimmed = trimmed.substring(trimmed.indexOf('\n') + 1);
        }
        if (trimmed.endsWith("```")) {
            trimmed = trimmed.substring(0, trimmed.lastIndexOf("```"));
        }
        return trimmed;
    }
}
