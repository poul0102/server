package dev.mps.domain.auth.controller;

import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.common.security.jwt.JwtTokenProvider;
import dev.mps.domain.auth.dto.*;
import dev.mps.domain.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Auth", description = "인증/인가 관련 API")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final JwtTokenProvider jwtTokenProvider;

    @Value("${jwt.cookie.secure}")
    private boolean cookieSecure;

    @Operation(
            summary = "로그인",
            description = "사용자 로그인 후 AccessToken과 RefreshToken을 발급합니다."
    )
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResDto>> login(
            @RequestBody LoginReqDto loginReqDto
    ) {
        LoginResDto loginResDto = authService.login(loginReqDto);
        return createCookieResponse(
                loginResDto,
                loginResDto.refreshToken(),
                jwtTokenProvider.getRefreshTokenExpiration() / 1000
        );
    }

    @Operation(
            summary = "로그아웃",
            description = "RefreshToken을 사용하여 로그아웃 처리합니다."
    )
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @CookieValue(value = "refreshToken", required = false) String refreshToken
    ) {
        if (refreshToken != null) {
            authService.logout(refreshToken);
        }
        return createCookieResponse(null, "", 0);
    }

    @Operation(
            summary = "토큰 재발급",
            description = "RefreshToken을 검증하여 새로운 AccessToken을 발급합니다."
    )
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshResDto>> refresh(
            @CookieValue(value = "refreshToken") String refreshToken
    ) {
        RefreshResDto refreshResDto = authService.refresh(refreshToken);
        return createCookieResponse(
                refreshResDto,
                refreshResDto.refreshToken(),
                jwtTokenProvider.getRefreshTokenExpiration() / 1000
        );
    }

    private <T> ResponseEntity<ApiResponse<T>> createCookieResponse(T data, String refreshToken, long maxAgeSeconds) {
        ResponseCookie cookie = createRefreshTokenCookie(refreshToken, maxAgeSeconds);
        ResponseEntity<ApiResponse<T>> response = ApiResponse.success(SuccessCode.OK, data);
        
        return ResponseEntity.status(response.getStatusCode())
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(response.getBody());
    }

    private ResponseCookie createRefreshTokenCookie(String refreshToken, long maxAgeSeconds) {
        return ResponseCookie.from("refreshToken", refreshToken)
                .httpOnly(true)
                .secure(cookieSecure)
                .path("/")
                .maxAge(maxAgeSeconds)
                .sameSite("Lax")
                .build();
    }
}
