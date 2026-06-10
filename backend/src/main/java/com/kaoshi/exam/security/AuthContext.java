package com.kaoshi.exam.security;

import com.kaoshi.exam.exception.UnauthorizedException;

public final class AuthContext {

    private static final ThreadLocal<CurrentUser> HOLDER = new ThreadLocal<>();

    private AuthContext() {
    }

    public static void set(CurrentUser user) {
        HOLDER.set(user);
    }

    public static CurrentUser get() {
        CurrentUser user = HOLDER.get();
        if (user == null) {
            throw new UnauthorizedException("Login required");
        }
        return user;
    }

    public static void clear() {
        HOLDER.remove();
    }
}
