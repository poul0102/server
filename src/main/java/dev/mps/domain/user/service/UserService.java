package dev.mps.domain.user.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.user.dto.PasswordChangeReqDto;
import dev.mps.domain.user.dto.SignupReqDto;
import dev.mps.domain.user.dto.UserInfoResDto;
import dev.mps.domain.user.entity.User;
import dev.mps.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void signup(SignupReqDto signupReqDto) {
        try {
            String encodedPassword = passwordEncoder.encode(signupReqDto.password());

            User user = User.create(signupReqDto, encodedPassword);

            userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new CustomException(ErrorCode.CONFLICT, "이미 존재하는 아이디입니다.");
        }
    }

    @Transactional(readOnly = true)
    public UserInfoResDto getMyInfo(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 사용자에 대한 정보가 없습니다."));

        return UserInfoResDto.from(user);
    }

    @Transactional
    public void changePassword(String username, PasswordChangeReqDto passwordChangeReqDto) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new CustomException(ErrorCode.ENTITY_NOT_FOUND, "해당 사용자에 대한 정보가 없습니다."));

        if (!passwordEncoder.matches(passwordChangeReqDto.currentPassword(), user.getPassword())) {
            throw new CustomException(ErrorCode.INVALID_REQUEST, "비밀번호가 틀렸습니다.");
        }

        if (!passwordChangeReqDto.newPassword().equals(passwordChangeReqDto.confirmPassword())) {
            throw new CustomException(ErrorCode.INVALID_REQUEST, "새 비밀번호와 일치하지 않습니다.");
        }

        if (passwordEncoder.matches(passwordChangeReqDto.newPassword(), user.getPassword())) {
            throw new CustomException(ErrorCode.INVALID_REQUEST, "이전 비밀번호와 새 비밀번호가 동일합니다.");
        }

        user.changePassword(passwordEncoder.encode(passwordChangeReqDto.newPassword()));
    }
}
