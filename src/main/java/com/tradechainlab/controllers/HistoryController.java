package com.tradechainlab.controllers;

import com.tradechainlab.models.DepositRequest;
import com.tradechainlab.models.Transaction;
import com.tradechainlab.models.User;
import com.tradechainlab.models.enums.DepositStatus;
import com.tradechainlab.services.DepositService;
import com.tradechainlab.services.TransactionService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/history")
public class HistoryController {

    private final TransactionService transactionService;
    private final DepositService depositService;

    public HistoryController(TransactionService transactionService, DepositService depositService) {
        this.transactionService = transactionService;
        this.depositService = depositService;
    }

    @GetMapping
    public String transactionHistory(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();
        Long userId = user.getId();

        List<Transaction> transactions = transactionService.getUserTransactions(userId);

        List<DepositRequest> allDeposits = depositService.getUserDeposits(userId);
        List<DepositRequest> completedDeposits = allDeposits.stream()
                .filter(d -> d.getStatus() != DepositStatus.PENDING)
                .collect(Collectors.toList());
        List<DepositRequest> pendingDeposits = allDeposits.stream()
                .filter(d -> d.getStatus() == DepositStatus.PENDING)
                .collect(Collectors.toList());

        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("transactions", transactions);
        model.addAttribute("completedDeposits", completedDeposits);
        model.addAttribute("pendingDeposits", pendingDeposits);
        model.addAttribute("active", "history");

        return "history";
    }
}