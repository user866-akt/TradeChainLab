package com.tradechainlab.controllers;

import com.tradechainlab.dto.UpdateProfileDto;
import com.tradechainlab.models.User;
import com.tradechainlab.services.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private static final Logger log = LoggerFactory.getLogger(ProfileController.class);
    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String viewProfile(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();
        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("emailConfirmed", user.getEmailConfirmed());
        model.addAttribute("role", user.getRole().name().replace("ROLE_", ""));
        model.addAttribute("createdAt", user.getCreatedAt());
        model.addAttribute("active", "profile");

        UpdateProfileDto updateDto = new UpdateProfileDto();
        updateDto.setUsername(user.getUsername());
        updateDto.setEmail(user.getEmail());
        model.addAttribute("updateProfileDto", updateDto);

        return "profile";
    }

    @PostMapping("/update")
    public String updateProfile(@Valid @ModelAttribute("updateProfileDto") UpdateProfileDto dto,
                                BindingResult result,
                                Authentication auth,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User currentUser = (User) auth.getPrincipal();

        if (result.hasErrors()) {
            model.addAttribute("user", currentUser);
            model.addAttribute("username", currentUser.getUsername());
            model.addAttribute("emailConfirmed", currentUser.getEmailConfirmed());
            model.addAttribute("role", currentUser.getRole().name().replace("ROLE_", ""));
            model.addAttribute("createdAt", currentUser.getCreatedAt());
            model.addAttribute("active", "profile");
            return "profile";
        }

        try {
            userService.updateProfile(currentUser.getId(), dto);
            User updatedUser = userService.findById(currentUser.getId());
            UsernamePasswordAuthenticationToken newAuth =
                    new UsernamePasswordAuthenticationToken(updatedUser, auth.getCredentials(), auth.getAuthorities());
            SecurityContextHolder.getContext().setAuthentication(newAuth);

            redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        } catch (IllegalArgumentException e) {
            log.error("Profile update failed: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/profile";
    }

    @PostMapping("/resend-confirmation")
    public String resendConfirmation(Authentication auth, RedirectAttributes redirectAttributes) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();

        try {
            userService.resendConfirmationEmail(user.getId());
            redirectAttributes.addFlashAttribute("success", "Confirmation email sent! Please check your inbox.");
        } catch (Exception e) {
            log.error("Failed to resend confirmation email: {}", e.getMessage());
            redirectAttributes.addFlashAttribute("error", "Failed to send confirmation email. Please try again later.");
        }

        return "redirect:/profile";
    }
}