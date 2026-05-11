package com.tradechainlab.services.impl;

import com.tradechainlab.dto.UpdateProfileDto;
import com.tradechainlab.dto.UserRegistrationDto;
import com.tradechainlab.models.User;
import com.tradechainlab.models.enums.Role;
import com.tradechainlab.repositories.UserRepository;
import com.tradechainlab.services.EmailService;
import com.tradechainlab.services.NotificationService;
import com.tradechainlab.services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final NotificationService notificationService;

    public UserServiceImpl(UserRepository userRepository,
                           PasswordEncoder passwordEncoder,
                           EmailService emailService,
                           NotificationService notificationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
        this.notificationService = notificationService;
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
        notificationService.onRegistrationComplete(user);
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

    @Transactional
    public void updateProfile(Long userId, UpdateProfileDto dto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.getUsername().equals(dto.getUsername())) {
            if (userRepository.existsByUsername(dto.getUsername())) {
                throw new IllegalArgumentException("Username already taken");
            }
            user.setUsername(dto.getUsername());
        }

        boolean emailChanged = !user.getEmail().equals(dto.getEmail());
        boolean passwordChanged = false;

        if (emailChanged) {
            if (userRepository.existsByEmail(dto.getEmail())) {
                throw new IllegalArgumentException("Email already exists");
            }
            user.setEmail(dto.getEmail());
            user.setEmailConfirmed(false);
            String confirmToken = UUID.randomUUID().toString();
            user.setEmailConfirmToken(confirmToken);
        }

        if (dto.getNewPassword() != null && !dto.getNewPassword().isEmpty()) {
            if (dto.getCurrentPassword() == null || dto.getCurrentPassword().isEmpty()) {
                throw new IllegalArgumentException("Current password is required to change password");
            }
            if (!passwordEncoder.matches(dto.getCurrentPassword(), user.getPasswordHash())) {
                throw new IllegalArgumentException("Current password is incorrect");
            }
            if (!dto.getNewPassword().equals(dto.getConfirmNewPassword())) {
                throw new IllegalArgumentException("New passwords do not match");
            }
            user.setPasswordHash(passwordEncoder.encode(dto.getNewPassword()));
            passwordChanged = true;
        }

        user = userRepository.save(user);

        if (emailChanged) {
            notificationService.onEmailChanged(user);
            emailService.sendConfirmationEmail(user.getEmail(), user.getUsername(), user.getEmailConfirmToken());
        }
        if (passwordChanged) {
            notificationService.onPasswordChanged(user);
        }

        log.info("Profile updated for user: {}", user.getUsername());
    }

    @Transactional
    public void resendConfirmationEmail(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (user.getEmailConfirmed()) {
            throw new IllegalArgumentException("Email already confirmed");
        }

        if (user.getEmailConfirmToken() == null) {
            user.setEmailConfirmToken(UUID.randomUUID().toString());
            userRepository.save(user);
        }

        emailService.sendConfirmationEmail(user.getEmail(), user.getUsername(), user.getEmailConfirmToken());
        log.info("Confirmation email resent to: {}", user.getEmail());
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}