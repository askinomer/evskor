package com.evskor.config;

import com.evskor.entity.User;
import jakarta.servlet.http.HttpSession;

public final class SessionUtils {

    private SessionUtils() {}

    public static User currentUser(HttpSession session) {
        if (session == null) return null;
        Object u = session.getAttribute(LoginInterceptor.SESSION_USER_KEY);
        return (u instanceof User) ? (User) u : null;
    }

    public static void login(HttpSession session, User user) {
        session.setAttribute(LoginInterceptor.SESSION_USER_KEY, user);
    }

    public static void logout(HttpSession session) {
        if (session != null) {
            session.invalidate();
        }
    }
}
