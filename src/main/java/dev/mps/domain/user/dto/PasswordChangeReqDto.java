package dev.mps.domain.user.dto;

import dev.mps.common.validation.PasswordMatches;
import dev.mps.common.validation.ValidPassword;
import jakarta.validation.constraints.NotBlank;

@PasswordMatches
public record PasswordChangeReqDto(

        @NotBlank(message = "현재 비밀번호 입력은 필수입니다.")
        String currentPassword,

        @ValidPassword
        @NotBlank(message = "새 비밀번호를 입력해주세요.")
        String newPassword,

        @NotBlank(message = "비밀번호 확인은 필수입니다.")
        String confirmPassword
) {
}
