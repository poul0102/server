package dev.mps.domain.auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

public record LoginResDto(
        String accessToken,
        @JsonIgnore String refreshToken,
        String role
) {
}
