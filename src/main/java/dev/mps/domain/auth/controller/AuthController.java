package dev.mps.domain.auth.controller;

import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.domain.auth.dto.*;
import dev.mps.domain.auth.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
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

    @Operation(
            summary = "로그인",
            description = "사용자 로그인 후 AccessToken과 RefreshToken을 발급합니다."
    )
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResDto>> login(
            @RequestBody LoginReqDto loginReqDto
    ) {
        return ApiResponse.success(SuccessCode.OK, authService.login(loginReqDto));
    }

    @Operation(
            summary = "로그아웃",
            description = "RefreshToken을 사용하여 로그아웃 처리합니다."
    )
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(
            @RequestBody LogoutReqDto logoutReqDto
    ) {
        authService.logout(logoutReqDto.refreshToken());
        return ApiResponse.success(SuccessCode.OK, null);
    }

    @Operation(
            summary = "토큰 재발급",
            description = "RefreshToken을 검증하여 새로운 AccessToken을 발급합니다."
    )
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshResDto>> refresh(
            @RequestBody RefreshReqDto refreshReqDto
    ) {
        return ApiResponse.success(SuccessCode.OK, authService.refresh(refreshReqDto.refreshToken()));
    }
}
