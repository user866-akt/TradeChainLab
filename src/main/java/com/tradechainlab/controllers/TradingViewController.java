package com.tradechainlab.controllers;

import com.tradechainlab.models.User;
import com.tradechainlab.models.enums.CurrencyType;
import com.tradechainlab.repositories.CurrencyRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/chart")
public class TradingViewController {

    private final CurrencyRepository currencyRepository;

    public TradingViewController(CurrencyRepository currencyRepository) {
        this.currencyRepository = currencyRepository;
    }

    @GetMapping
    public String chart(Authentication auth, Model model) {

        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User user) {
            model.addAttribute("user", user);
            model.addAttribute("username", user.getUsername());
        }

        model.addAttribute("cryptoCurrencies",
                currencyRepository.findByType(CurrencyType.CRYPTO));

        model.addAttribute("fiatCurrencies",
                currencyRepository.findByType(CurrencyType.FIAT));

        model.addAttribute("active", "chart");

        return "chart";
    }
}