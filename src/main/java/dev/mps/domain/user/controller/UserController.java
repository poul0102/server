package dev.mps.domain.user.controller;

import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.domain.user.dto.PasswordChangeReqDto;
import dev.mps.domain.user.dto.SignupReqDto;
import dev.mps.domain.user.dto.UserInfoResDto;
import dev.mps.domain.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Void>> signup(@RequestBody @Valid SignupReqDto signupReqDto) {
        userService.signup(signupReqDto);

        return ApiResponse.success(SuccessCode.CREATED, null);
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserInfoResDto>> getMyInfo(
            @AuthenticationPrincipal String username
    ) {
        UserInfoResDto userInfoResDto = userService.getMyInfo(username);

        return ApiResponse.success(SuccessCode.OK, userInfoResDto);
    }

    @PatchMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal String username,
            @Valid @RequestBody PasswordChangeReqDto passwordChangeReqDto
    ) {
        userService.changePassword(username, passwordChangeReqDto);
        return ApiResponse.success(SuccessCode.OK, null);
    }
}
