package dev.mps.domain.auth.controller;

import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.domain.auth.dto.*;
import dev.mps.domain.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResDto>> login(@RequestBody LoginReqDto loginReqDto) {
        LoginResDto loginResDto = authService.login(loginReqDto);
        return ResponseEntity.ok(ApiResponse.success(SuccessCode.OK, loginResDto));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestBody LogoutReqDto logoutReqDto) {
        authService.logout(logoutReqDto.refreshToken());
        return ResponseEntity.ok(ApiResponse.success(SuccessCode.OK, null));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<RefreshResDto>> refresh(@RequestBody RefreshReqDto refreshReqDto) {
        RefreshResDto refreshResDto = authService.refresh(refreshReqDto.refreshToken());
        return ResponseEntity.ok(ApiResponse.success(SuccessCode.OK, refreshResDto));
    }
}
