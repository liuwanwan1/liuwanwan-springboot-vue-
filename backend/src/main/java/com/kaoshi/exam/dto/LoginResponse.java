package com.kaoshi.exam.dto;

public record LoginResponse(
        String token,
        UserDto user
) {
}
