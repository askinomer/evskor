package com.evskor.controller;

import com.evskor.config.SessionUtils;
import com.evskor.entity.User;
import com.evskor.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // ---------------- LOGIN ----------------
    @GetMapping("/login")
    public String loginPage(HttpSession session, Model model) {
        if (SessionUtils.currentUser(session) != null) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/login")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          HttpSession session,
                          RedirectAttributes ra) {
        Optional<User> userOpt = userService.authenticate(username, password);
        if (userOpt.isEmpty()) {
            ra.addFlashAttribute("error", "Invalid username or password.");
            return "redirect:/login";
        }
        SessionUtils.login(session, userOpt.get());

        // After-login redirect (set by LoginInterceptor)
        Object target = session.getAttribute("REDIRECT_AFTER_LOGIN");
        session.removeAttribute("REDIRECT_AFTER_LOGIN");
        if (target instanceof String s && !s.isBlank() && !s.equals("/login")) {
            return "redirect:" + s;
        }
        return "redirect:/";
    }

    // ---------------- REGISTER ----------------
    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        if (SessionUtils.currentUser(session) != null) {
            return "redirect:/";
        }
        return "register";
    }

    @PostMapping("/register")
    public String doRegister(@RequestParam String username,
                             @RequestParam String password,
                             RedirectAttributes ra) {
        try {
            userService.register(username, password);
            ra.addFlashAttribute("success", "Account created. Please log in.");
            return "redirect:/login";
        } catch (IllegalArgumentException ex) {
            ra.addFlashAttribute("error", ex.getMessage());
            return "redirect:/register";
        }
    }

    // ---------------- LOGOUT ----------------
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        SessionUtils.logout(session);
        return "redirect:/login";
    }
}
