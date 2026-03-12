package dev.mps.domain.auth.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

public record RefreshResDto(
        String accessToken,
        @JsonIgnore String refreshToken
) {
}
