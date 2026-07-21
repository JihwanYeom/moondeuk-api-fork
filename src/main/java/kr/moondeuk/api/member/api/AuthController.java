package kr.moondeuk.api.member.api;

import kr.moondeuk.api.member.api.dto.GoogleLoginRequest;
import kr.moondeuk.api.member.api.dto.LoginResponse;
import kr.moondeuk.api.member.api.dto.RefreshRequest;
import kr.moondeuk.api.member.api.dto.TokenResponse;
import kr.moondeuk.api.member.application.AuthService;
import kr.moondeuk.api.member.domain.LoginProvider;
import kr.moondeuk.api.shared.auth.TokenPair;
import kr.moondeuk.api.shared.auth.TokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final TokenService tokenService;

    @PostMapping("/google")
    public LoginResponse loginWithGoogle(@RequestBody GoogleLoginRequest request) {
        return LoginResponse.from(authService.login(LoginProvider.GOOGLE, request.idToken()));
    }

    @PostMapping("/refresh")
    public TokenResponse refresh(@RequestBody RefreshRequest request) {
        TokenPair pair = tokenService.rotate(request.refreshToken());
        return new TokenResponse(pair.accessToken(), pair.refreshToken());
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout(@RequestBody RefreshRequest request) {
        tokenService.revoke(request.refreshToken());
    }
}
