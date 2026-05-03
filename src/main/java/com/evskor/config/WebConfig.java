package com.evskor.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final LoginInterceptor loginInterceptor;

    public WebConfig(LoginInterceptor loginInterceptor) {
        this.loginInterceptor = loginInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // Protect all CRUD endpoints; allow public browsing of the index, login, register, image stream and static assets.
        registry.addInterceptor(loginInterceptor)
                .addPathPatterns(
                        "/reviews/new",
                        "/reviews/create",
                        "/reviews/*/edit",
                        "/reviews/*/update",
                        "/reviews/*/delete",
                        "/my-reviews"
                )
                .excludePathPatterns(
                        "/", "/login", "/register", "/logout",
                        "/reviews", "/reviews/", "/reviews/search",
                        "/reviews/*/details", "/reviews/*/image",
                        "/css/**", "/js/**", "/images/**", "/webjars/**", "/favicon.ico"
                );
    }
}
