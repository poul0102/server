package dev.mps.domain.user.dto;

import dev.mps.common.validation.ValidPassword;
import dev.mps.common.validation.ValidUsername;
import jakarta.validation.constraints.NotBlank;

public record SignupReqDto(

        @ValidUsername
        String username,

        @ValidPassword
        String password,

        @NotBlank(message = "이름은 필수입니다.")
        String name
) {
}
