package dev.mps.domain.user.dto;

import dev.mps.domain.user.entity.User;

public record UserInfoResDto(
    Long id,
    String username,
    String name,
    String role
) {
    public static UserInfoResDto from(User user) {
        return new UserInfoResDto(
                user.getId(),
                user.getUsername(),
                user.getName(),
                user.getRole().name()
        );
    }
}
