package dev.mps.domain.user.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.domain.user.dto.SignupReqDto;
import dev.mps.domain.user.entity.Role;
import dev.mps.domain.user.entity.User;
import dev.mps.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public void signup(SignupReqDto signupReqDto) {
        if (userRepository.existsByUsername(signupReqDto.username())) {
            throw new CustomException(ErrorCode.CONFLICT, "이미 존재하는 아이디입니다.");
        }

        try {
            User user = User.builder()
                    .username(signupReqDto.username())
                    .password(passwordEncoder.encode(signupReqDto.password()))
                    .name(signupReqDto.name())
                    .role(Role.USER)
                    .build();

            userRepository.save(user);
        } catch (DataIntegrityViolationException e) {
            throw new CustomException(ErrorCode.CONFLICT, "이미 존재하는 아이디입니다.");
        }
    }
}
