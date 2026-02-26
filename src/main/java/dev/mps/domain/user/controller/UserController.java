package dev.mps.domain.user.controller;

import dev.mps.common.response.ApiResponse;
import dev.mps.common.response.SuccessCode;
import dev.mps.common.security.CustomUserDetails;
import dev.mps.domain.user.dto.PasswordChangeReqDto;
import dev.mps.domain.user.dto.SignupReqDto;
import dev.mps.domain.user.dto.UserInfoResDto;
import dev.mps.domain.user.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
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

@Tag(name = "Users", description = "사용자 관련 API")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(
            summary = "회원가입",
            description = "아이디, 비밀번호, 이름을 입력받아 회원가입을 진행합니다.",
            requestBody =  @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "회원 가입에 필요한 정보(username, password, name)"
            )
    )
    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<Void>> signup(
            @RequestBody @Valid SignupReqDto signupReqDto
    ) {
        userService.signup(signupReqDto);

        return ApiResponse.success(SuccessCode.CREATED, null);
    }

    @Operation(
            summary = "사용자 정보 조회",
            description = "현재 로그인한 사용자의 정보를 조회합니다."
    )
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserInfoResDto>> getMyInfo(
            @AuthenticationPrincipal CustomUserDetails userDetails
    ) {
        return ApiResponse.success(SuccessCode.OK, userService.getMyInfo(userDetails.getId()));
    }

    @Operation(
            summary = "비밀번호 변경",
            description = "현재 비밀번호를 확인 후 새 비밀번호로 변경합니다.",
            requestBody =  @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "비밀번호 변경에 필요한 정보(현재 비밀번호, 새 비밀번호, 새 비밀번호 확인)"
            )
    )
    @PatchMapping("/me/password")
    public ResponseEntity<ApiResponse<Void>> changePassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody PasswordChangeReqDto passwordChangeReqDto
    ) {
        userService.changePassword(userDetails.getId(), passwordChangeReqDto);
        return ApiResponse.success(SuccessCode.OK, null);
    }
}
