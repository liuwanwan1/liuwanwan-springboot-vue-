package com.kaoshi.exam.dto;

import com.kaoshi.exam.model.UserRole;

public record UserDto(
        Long id,
        String username,
        String displayName,
        UserRole role
) {
}
