package com.kaoshi.exam.repository;

import com.kaoshi.exam.model.User;
import com.kaoshi.exam.model.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    boolean existsByUsername(String username);

    long countByRole(UserRole role);
}
