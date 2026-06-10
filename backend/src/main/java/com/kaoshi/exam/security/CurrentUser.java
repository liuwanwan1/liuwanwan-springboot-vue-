package com.kaoshi.exam.security;

import com.kaoshi.exam.model.UserRole;

public record CurrentUser(
        Long id,
        String username,
        String displayName,
        UserRole role
) {
}
