package kr.moondeuk.api.review.exception;

public class QuizNotFoundException extends RuntimeException {
    public QuizNotFoundException(String quizId) {
        super("퀴즈를 찾을 수 없습니다." + quizId);
    }
}
