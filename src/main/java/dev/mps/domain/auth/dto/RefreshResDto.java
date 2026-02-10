package dev.mps.domain.auth.dto;

public record RefreshResDto(
        String accessToken,
        String refreshToken
) {
}
