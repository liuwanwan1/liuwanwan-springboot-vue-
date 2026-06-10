package com.kaoshi.exam.controller;

import com.kaoshi.exam.dto.LoginRequest;
import com.kaoshi.exam.dto.LoginResponse;
import com.kaoshi.exam.dto.Mapper;
import com.kaoshi.exam.dto.UserDto;
import com.kaoshi.exam.security.AuthContext;
import com.kaoshi.exam.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/me")
    public UserDto me() {
        return Mapper.toUserDto(AuthContext.get());
    }
}
