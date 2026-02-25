package dev.mps.common.validation;

import dev.mps.domain.user.dto.PasswordChangeReqDto;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PasswordMatchesValidator implements ConstraintValidator<PasswordMatches, PasswordChangeReqDto> {

    @Override
    public boolean isValid(PasswordChangeReqDto dto, ConstraintValidatorContext context) {
        if (dto == null) return true;

        String newPassword = dto.newPassword();
        String confirmPassword = dto.confirmPassword();

        if (newPassword == null || confirmPassword == null) return true;

        boolean matches =  dto.newPassword().equals(dto.confirmPassword());

        if (!matches) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("새 비밀번호와 비밀번호 확인이 일치하지 않습니다.")
                    .addPropertyNode("confirmPassword")
                    .addConstraintViolation();
        }

        return matches;
    }
}
