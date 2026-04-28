package com.tradechainlab.controllers;

import com.tradechainlab.dto.UserRegistrationDto;
import com.tradechainlab.models.User;
import com.tradechainlab.services.DepositService;
import com.tradechainlab.services.TransactionService;
import com.tradechainlab.services.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.stream.Collectors;

@Controller
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);
    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final TransactionService transactionService;

    public AuthController(UserService userService, AuthenticationManager authenticationManager, TransactionService transactionService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.transactionService = transactionService;
    }

    @GetMapping("/")
    public String home(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            User user = (User) authentication.getPrincipal();
            model.addAttribute("user", user);
            model.addAttribute("username", user.getUsername());
        }
        model.addAttribute("active", "home");
        return "index";
    }

    @GetMapping("/login")
    public String loginForm(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            @RequestParam(required = false) String registered,
                            Model model) {
        if (error != null) {
            model.addAttribute("error", "Invalid username/email or password");
        }
        if (logout != null) {
            model.addAttribute("logout", "You have been successfully logged out");
        }
        if (registered != null) {
            model.addAttribute("registered", "Registration successful! Please check your email.");
        }

        model.addAttribute("user", new UserRegistrationDto());
        return "login";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") UserRegistrationDto dto,
                           BindingResult result,
                           Model model) {
        if (result.hasErrors()) {
            model.addAttribute("registerError", "Please fix the errors below");
            model.addAttribute("user", dto);
            return "login";
        }

        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            model.addAttribute("registerError", "Passwords do not match");
            model.addAttribute("user", dto);
            return "login";
        }

        try {
            User user = userService.register(dto);
            autoLogin(user.getUsername(), dto.getPassword());
            return "redirect:/dashboard";
        } catch (IllegalArgumentException e) {
            log.error("Registration failed: {}", e.getMessage());
            model.addAttribute("registerError", e.getMessage());
            model.addAttribute("user", dto);
            return "login";
        }
    }

    private void autoLogin(String username, String password) {
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(username, password);
        Authentication authentication = authenticationManager.authenticate(authToken);
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        if (authentication != null && authentication.isAuthenticated()) {
            User user = (User) authentication.getPrincipal();
            model.addAttribute("user", user);
            model.addAttribute("username", user.getUsername());
            model.addAttribute("email", user.getEmail());
            model.addAttribute("emailConfirmed", user.getEmailConfirmed());
            model.addAttribute("role", user.getRole().name().replace("ROLE_", ""));
            model.addAttribute("createdAt", user.getCreatedAt());
            model.addAttribute("active", "dashboard");

            model.addAttribute("recentTransactions", transactionService.getUserTransactions(user.getId()).stream()
                    .limit(5)
                    .collect(Collectors.toList()));
        }
        return "dashboard";
    }
}