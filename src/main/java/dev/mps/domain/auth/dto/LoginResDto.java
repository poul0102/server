package dev.mps.domain.auth.dto;

public record LoginResDto(
        String accessToken,
        String refreshToken,
        String role
) {
}
