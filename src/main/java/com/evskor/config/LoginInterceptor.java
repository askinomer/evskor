package com.evskor.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class LoginInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER_KEY = "LOGGED_IN_USER";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        HttpSession session = request.getSession(false);
        boolean loggedIn = session != null && session.getAttribute(SESSION_USER_KEY) != null;

        if (!loggedIn) {
            // Store originally requested URL so we can come back after login
            String target = request.getRequestURI();
            String query = request.getQueryString();
            if (query != null) target = target + "?" + query;
            request.getSession(true).setAttribute("REDIRECT_AFTER_LOGIN", target);

            response.sendRedirect(request.getContextPath() + "/login");
            return false;
        }
        return true;
    }
}
