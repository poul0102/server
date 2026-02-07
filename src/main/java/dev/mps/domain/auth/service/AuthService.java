package dev.mps.domain.auth.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.common.security.jwt.JwtTokenProvider;
import dev.mps.domain.auth.dto.LoginReqDto;
import dev.mps.domain.auth.dto.LoginResDto;
import dev.mps.domain.user.entity.User;
import dev.mps.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public LoginResDto login(LoginReqDto loginReqDto) {
        User user = userRepository.findByUsername(loginReqDto.username())
                .orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(loginReqDto.password(), user.getPassword())) {
            throw new CustomException(ErrorCode.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        String token = jwtTokenProvider.createToken(user.getUsername(), user.getRole().name());

        return new LoginResDto(token, user.getRole().name());
    }
}
