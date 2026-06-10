package com.kaoshi.exam.service;

import com.kaoshi.exam.dto.LoginRequest;
import com.kaoshi.exam.dto.LoginResponse;
import com.kaoshi.exam.dto.Mapper;
import com.kaoshi.exam.exception.UnauthorizedException;
import com.kaoshi.exam.model.User;
import com.kaoshi.exam.repository.UserRepository;
import com.kaoshi.exam.security.CurrentUser;
import com.kaoshi.exam.security.TokenStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final TokenStore tokenStore;

    public AuthService(UserRepository userRepository, TokenStore tokenStore) {
        this.userRepository = userRepository;
        this.tokenStore = tokenStore;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.username())
                .filter(found -> found.getPassword().equals(request.password()))
                .orElseThrow(() -> new UnauthorizedException("Invalid username or password"));

        CurrentUser currentUser = new CurrentUser(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getRole()
        );
        String token = tokenStore.issue(currentUser);
        return new LoginResponse(token, Mapper.toUserDto(user));
    }
}
