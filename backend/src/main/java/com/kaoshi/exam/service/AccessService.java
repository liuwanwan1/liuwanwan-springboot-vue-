package com.kaoshi.exam.service;

import com.kaoshi.exam.exception.ForbiddenException;
import com.kaoshi.exam.model.User;
import com.kaoshi.exam.model.UserRole;
import com.kaoshi.exam.repository.UserRepository;
import com.kaoshi.exam.security.AuthContext;
import com.kaoshi.exam.security.CurrentUser;
import org.springframework.stereotype.Service;

@Service
public class AccessService {

    private final UserRepository userRepository;

    public AccessService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public CurrentUser currentUser() {
        return AuthContext.get();
    }

    public User currentUserEntity() {
        CurrentUser current = AuthContext.get();
        return userRepository.findById(current.id())
                .orElseThrow(() -> new ForbiddenException("Current user no longer exists"));
    }

    public CurrentUser requireAdmin() {
        CurrentUser user = AuthContext.get();
        if (user.role() != UserRole.ADMIN) {
            throw new ForbiddenException("Admin role required");
        }
        return user;
    }

    public CurrentUser requireStudent() {
        CurrentUser user = AuthContext.get();
        if (user.role() != UserRole.STUDENT) {
            throw new ForbiddenException("Student role required");
        }
        return user;
    }

    public boolean isAdmin() {
        return AuthContext.get().role() == UserRole.ADMIN;
    }
}
