package kr.moondeuk.api.review.infrastructure;

import kr.moondeuk.api.review.domain.QuizCommand;
import kr.moondeuk.api.review.exception.QuizJsonParseException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JacksonQuizDraftParserTest {

    private final JacksonQuizDraftParser parser = new JacksonQuizDraftParser();

    @Test
    void 정상_JSON을_QuizDraft_목록으로_파싱한다() {
        String json = """
                {
                  "quizzes": [
                    {"question": "DDD란?", "answer": "도메인 주도 설계"},
                    {"question": "TDD란?", "answer": "테스트 주도 개발"}
                  ]
                }
                """;

        List<QuizCommand> drafts = parser.parse(json);

        assertThat(drafts).containsExactly(
                new QuizCommand("DDD란?", "도메인 주도 설계"),
                new QuizCommand("TDD란?", "테스트 주도 개발")
        );
    }

    @Test
    void 마크다운_코드펜스로_감싸인_JSON도_파싱한다() {
        String fenced = """
                ```json
                {
                  "quizzes": [
                    {"question": "DDD란?", "answer": "도메인 주도 설계"}
                  ]
                }
                ```
                """;

        List<QuizCommand> drafts = parser.parse(fenced);

        assertThat(drafts).containsExactly(new QuizCommand("DDD란?", "도메인 주도 설계"));
    }

    @Test
    void JSON이_아닌_응답이면_QuizJsonParseException을_던진다() {
        String notJson = "죄송합니다. 퀴즈를 생성할 수 없습니다.";

        assertThatThrownBy(() -> parser.parse(notJson))
                .isInstanceOf(QuizJsonParseException.class);
    }
}
