package kr.moondeuk.api.review.application;

import kr.moondeuk.api.review.domain.QuizCommand;

import java.util.List;

public interface QuizCommandParser {

    List<QuizCommand> parse(String json);
}
