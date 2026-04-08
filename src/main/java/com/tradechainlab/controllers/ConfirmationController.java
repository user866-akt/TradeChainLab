package com.tradechainlab.controllers;

import com.tradechainlab.services.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ConfirmationController {

    private static final Logger log = LoggerFactory.getLogger(ConfirmationController.class);
    private final UserService userService;

    public ConfirmationController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/confirm")
    public String confirmEmail(@RequestParam("token") String token, Model model) {
        boolean confirmed = userService.confirmEmail(token);
        if (confirmed) {
            model.addAttribute("message", "Email confirmed successfully! You can now login.");
            model.addAttribute("success", true);
        } else {
            log.warn("Invalid confirmation token: {}", token);
            model.addAttribute("message", "Invalid or expired confirmation link.");
            model.addAttribute("success", false);
        }
        return "confirmation";
    }
}