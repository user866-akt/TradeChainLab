package com.tradechainlab.controllers;

import com.tradechainlab.dto.WalletDto;
import com.tradechainlab.models.User;
import com.tradechainlab.services.ExchangeRateService;
import com.tradechainlab.services.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/wallets")
public class WalletController {

    private final WalletService walletService;
    private final ExchangeRateService exchangeRateService;

    public WalletController(WalletService walletService, ExchangeRateService exchangeRateService) {
        this.walletService = walletService;
        this.exchangeRateService = exchangeRateService;
    }

    @GetMapping
    public String listWallets(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();
        Long userId = user.getId();

        List<WalletDto> wallets = walletService.getUserWallets(userId);
        BigDecimal totalBalanceUsd = walletService.getTotalBalanceInUsd(userId);

        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("wallets", wallets);
        model.addAttribute("totalBalance", formatCurrency(totalBalanceUsd, "USD"));
        model.addAttribute("selectedCurrency", "USD");
        model.addAttribute("availableCurrencies", exchangeRateService.getAvailableFiatCurrencies());
        model.addAttribute("active", "wallets");

        return "wallets";
    }

    @GetMapping("/api/total-balance")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getTotalBalance(
            @RequestParam String currency,
            Authentication auth) {

        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            User user = (User) auth.getPrincipal();
            BigDecimal total = walletService.getTotalBalanceInCurrency(user.getId(), currency);
            return ResponseEntity.ok(Map.of(
                    "amount", total,
                    "currency", currency,
                    "formatted", formatCurrency(total, currency)
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to calculate balance"));
        }
    }

    private String formatCurrency(BigDecimal amount, String currency) {
        return switch (currency.toUpperCase()) {
            case "USD" -> String.format("$%,.2f", amount);
            case "EUR" -> String.format("€%,.2f", amount);
            case "GBP" -> String.format("£%,.2f", amount);
            case "RUB" -> String.format("%,.2f ₽", amount);
            case "JPY" -> String.format("¥%,.0f", amount);
            default -> String.format("%.8f %s", amount, currency);
        };
    }
}