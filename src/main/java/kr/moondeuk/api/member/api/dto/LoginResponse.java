package kr.moondeuk.api.member.api.dto;

import kr.moondeuk.api.member.application.dto.LoginResult;

public record LoginResponse(String accessToken, String refreshToken, boolean onboardCompleted) {

    public static LoginResponse from(LoginResult result) {
        return new LoginResponse(result.accessToken(), result.refreshToken(), result.onboardCompleted());
    }
}
