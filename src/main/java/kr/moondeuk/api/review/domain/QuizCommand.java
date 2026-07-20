package kr.moondeuk.api.review.domain;

public record QuizCommand(String question, String answer) {

    public boolean isValid() {
        return question != null && !question.isBlank()
                && answer != null && !answer.isBlank();
    }
}
