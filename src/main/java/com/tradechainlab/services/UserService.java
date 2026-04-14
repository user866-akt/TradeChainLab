package com.tradechainlab.services;

import com.tradechainlab.dto.UserRegistrationDto;
import com.tradechainlab.models.User;
import com.tradechainlab.models.enums.Role;
import com.tradechainlab.repositories.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    public UserService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    @Transactional
    public User register(UserRegistrationDto dto) {
        if (!dto.getPassword().equals(dto.getConfirmPassword())) {
            throw new IllegalArgumentException("Passwords do not match");
        }
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email already exists");
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username already taken");
        }
        String confirmToken = UUID.randomUUID().toString();
        User user = User.builder()
                .email(dto.getEmail())
                .username(dto.getUsername())
                .passwordHash(passwordEncoder.encode(dto.getPassword()))
                .role(Role.ROLE_USER)
                .emailConfirmed(false)
                .emailConfirmToken(confirmToken)
                .createdAt(LocalDateTime.now())
                .build();

        user = userRepository.save(user);
        emailService.sendConfirmationEmail(dto.getEmail(), dto.getUsername(), confirmToken);
        return user;
    }

    @Transactional
    public boolean confirmEmail(String token) {
        User user = userRepository.findByEmailConfirmToken(token);
        if (user == null || user.getEmailConfirmed()) {
            return false;
        }
        user.setEmailConfirmed(true);
        user.setEmailConfirmToken(null);
        userRepository.save(user);
        return true;
    }
}