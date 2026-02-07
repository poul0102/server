package dev.mps.domain.auth.dto;

public record LoginReqDto(
        String username,
        String password
) {
}
