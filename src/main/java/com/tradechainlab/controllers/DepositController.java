package com.tradechainlab.controllers;

import com.tradechainlab.dto.DepositRequestDto;
import com.tradechainlab.models.DepositRequest;
import com.tradechainlab.models.User;
import com.tradechainlab.models.enums.DepositStatus;
import com.tradechainlab.repositories.CurrencyRepository;
import com.tradechainlab.services.DepositService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/deposit")
public class DepositController {

    private final DepositService depositService;
    private final CurrencyRepository currencyRepository;

    public DepositController(DepositService depositService, CurrencyRepository currencyRepository) {
        this.depositService = depositService;
        this.currencyRepository = currencyRepository;
    }

    @GetMapping("/new")
    public String showDepositForm(@RequestParam(required = false) String currency,
                                  Model model,
                                  Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }
        User user = (User) auth.getPrincipal();
        Long userId = user.getId();

        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("currencies", currencyRepository.findAll());
        DepositRequestDto dto = new DepositRequestDto();
        if (currency != null && !currency.isEmpty()) {
            dto.setCurrencyCode(currency);
        }
        model.addAttribute("depositRequest", dto);

        model.addAttribute("pendingDeposits", depositService.getPendingDeposits(userId));
        model.addAttribute("active", "deposit");
        return "deposit-form";
    }

    @PostMapping("/new")
    public String createDeposit(@Valid @ModelAttribute("depositRequest") DepositRequestDto dto,
                                BindingResult result,
                                Authentication auth,
                                Model model,
                                RedirectAttributes redirectAttributes) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            model.addAttribute("currencies", currencyRepository.findAll());
            return "deposit-form";
        }

        try {
            Long userId = ((User) auth.getPrincipal()).getId();
            depositService.createDepositRequest(userId, dto);
            redirectAttributes.addFlashAttribute("success",
                    "Deposit request created! Please check your email to confirm.");
            return "redirect:/deposit/history";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("currencies", currencyRepository.findAll());
            return "deposit-form";
        }
    }

    @GetMapping("/confirm")
    public String confirmDeposit(@RequestParam("token") String token, Model model) {
        boolean confirmed = depositService.confirmDeposit(token);
        model.addAttribute("success", confirmed);
        model.addAttribute("message", confirmed ?
                "Deposit confirmed successfully!" :
                "Invalid, expired, or already processed deposit link.");
        return "deposit-confirmation";
    }

//    @GetMapping("/history")
//    public String depositHistory(Authentication auth, Model model) {
//        if (auth == null || !auth.isAuthenticated()) {
//            return "redirect:/login";
//        }
//        User user = (User) auth.getPrincipal();
//        Long userId = user.getId();
//        List<DepositRequest> allDeposits = depositService.getUserDeposits(userId);
//        List<DepositRequest> completedDeposits = allDeposits.stream()
//                .filter(d -> d.getStatus() != DepositStatus.PENDING)
//                .collect(Collectors.toList());
//        List<DepositRequest> pendingDeposits = allDeposits.stream()
//                .filter(d -> d.getStatus() == DepositStatus.PENDING)
//                .collect(Collectors.toList());
//        model.addAttribute("user", user);
//        model.addAttribute("username", user.getUsername());
//        model.addAttribute("completedDeposits", completedDeposits);
//        model.addAttribute("pendingDeposits", pendingDeposits);
//        model.addAttribute("active", "history");
//        return "deposit-history";
//    }
}