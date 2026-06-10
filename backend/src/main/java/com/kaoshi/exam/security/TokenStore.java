package com.kaoshi.exam.security;

import org.springframework.stereotype.Component;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TokenStore {

    private final SecureRandom secureRandom = new SecureRandom();
    private final Map<String, CurrentUser> tokens = new ConcurrentHashMap<>();

    public String issue(CurrentUser user) {
        byte[] bytes = new byte[32];
        secureRandom.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        tokens.put(token, user);
        return token;
    }

    public Optional<CurrentUser> find(String token) {
        return Optional.ofNullable(tokens.get(token));
    }
}
