package kr.moondeuk.api.review.infrastructure;

import kr.moondeuk.api.review.application.QuizDraftParser;
import kr.moondeuk.api.review.domain.QuizCommand;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class JacksonQuizDraftParser implements QuizDraftParser {

    @Override
    public List<QuizCommand> parse(String json) {
        throw new UnsupportedOperationException("not implemented yet");
    }
}
