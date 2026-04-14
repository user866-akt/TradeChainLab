package com.tradechainlab.controllers;

import com.tradechainlab.dto.WalletDto;
import com.tradechainlab.models.User;
import com.tradechainlab.services.WalletService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/wallets")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @GetMapping
    public String listWallets(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();
        Long userId = user.getId();

        List<WalletDto> wallets = walletService.getUserWallets(userId);
        BigDecimal totalBalance = walletService.getTotalBalance(userId);

        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("wallets", wallets);
        model.addAttribute("totalBalance", totalBalance);
        model.addAttribute("active", "wallets");

        return "wallets";
    }
}