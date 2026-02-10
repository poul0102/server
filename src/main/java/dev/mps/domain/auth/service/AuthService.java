package dev.mps.domain.auth.service;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.common.security.TokenHashUtil;
import dev.mps.common.security.jwt.JwtTokenProvider;
import dev.mps.domain.auth.dto.LoginReqDto;
import dev.mps.domain.auth.dto.LoginResDto;
import dev.mps.domain.auth.dto.RefreshResDto;
import dev.mps.domain.auth.entity.RefreshToken;
import dev.mps.domain.auth.repository.RefreshTokenRepository;
import dev.mps.domain.user.entity.User;
import dev.mps.domain.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final RefreshTokenRepository refreshTokenRepository;

    @Transactional
    public LoginResDto login(LoginReqDto loginReqDto) {
        User user = userRepository.findByUsername(loginReqDto.username())
                .orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다."));

        if (!passwordEncoder.matches(loginReqDto.password(), user.getPassword())) {
            throw new CustomException(ErrorCode.UNAUTHORIZED, "아이디 또는 비밀번호가 올바르지 않습니다.");
        }

        refreshTokenRepository.findByUserId(user.getId()).ifPresent(refreshTokenRepository::delete);

        TokenPair tokenPair = issueTokens(user);

        return new LoginResDto(tokenPair.accessToken(), tokenPair.refreshToken(), user.getRole().name());
    }

    @Transactional
    public RefreshResDto refresh(String refreshToken) {
        jwtTokenProvider.validateToken(refreshToken);

        RefreshToken savedToken = findRefreshTokenByTokenValue(refreshToken);

        User user = userRepository.findById(savedToken.getUserId())
                .orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED));

        refreshTokenRepository.delete(savedToken);

        TokenPair tokenPair = issueTokens(user);

        return new RefreshResDto(tokenPair.accessToken(), tokenPair.refreshToken());
    }

    @Transactional
    public void logout(String refreshToken) {
        jwtTokenProvider.validateToken(refreshToken);

        RefreshToken savedToken = findRefreshTokenByTokenValue(refreshToken);

        refreshTokenRepository.delete(savedToken);
    }

    private RefreshToken findRefreshTokenByTokenValue(String refreshToken) {
        String refreshTokenHash = TokenHashUtil.hash(refreshToken);
        return refreshTokenRepository.findByToken(refreshTokenHash)
                .orElseThrow(() -> new CustomException(ErrorCode.UNAUTHORIZED));
    }

    private TokenPair issueTokens(User user) {
        String accessToken = jwtTokenProvider.createAccessToken(
                user.getUsername(),
                user.getRole().name()
        );

        String refreshToken = jwtTokenProvider.createRefreshToken(user.getId());
        String refreshTokenHash = TokenHashUtil.hash(refreshToken);

        RefreshToken refreshTokenEntity = new RefreshToken(
                user.getId(),
                refreshTokenHash,
                jwtTokenProvider.getRefreshTokenExpiredAt()
        );

        refreshTokenRepository.save(refreshTokenEntity);

        return new TokenPair(accessToken, refreshToken);
    }

    private record TokenPair(String accessToken, String refreshToken) {}
}
