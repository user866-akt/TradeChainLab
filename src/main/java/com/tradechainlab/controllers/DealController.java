package com.tradechainlab.controllers;

import com.tradechainlab.models.Deal;
import com.tradechainlab.models.User;
import com.tradechainlab.services.DealService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/deals")
public class DealController {

    private static final Logger log = LoggerFactory.getLogger(DealController.class);

    private final DealService dealService;

    public DealController(DealService dealService) {
        this.dealService = dealService;
    }

    @PostMapping("/respond/{orderId}")
    public String respondToOrder(@PathVariable Long orderId,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {

        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            Long userId = ((User) auth.getPrincipal()).getId();
            Deal deal = dealService.respondToOrder(orderId, userId);
            redirectAttributes.addFlashAttribute("success",
                    "Deal created! Proceed to confirmation.");
            return "redirect:/deals/" + deal.getId();
        } catch (Exception e) {
            log.error("Failed to respond to order #{}: {}", orderId, e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/orders";
        }
    }

    @GetMapping("/{id}")
    public String viewDeal(@PathVariable Long id,
                           Authentication auth,
                           Model model) {

        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();
        Deal deal = dealService.getDeal(id);

        if (!deal.getBuyer().getId().equals(user.getId()) &&
                !deal.getSeller().getId().equals(user.getId()) &&
                !user.isAdmin()) {
            return "redirect:/deals";
        }

        boolean isBuyer = deal.getBuyer().getId().equals(user.getId());
        boolean isSeller = deal.getSeller().getId().equals(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("deal", deal);
        model.addAttribute("isBuyer", isBuyer);
        model.addAttribute("isSeller", isSeller);
        model.addAttribute("canConfirm",
                (isBuyer && !deal.getBuyerConfirmed()) ||
                        (isSeller && !deal.getSellerConfirmed()));
        model.addAttribute("active", "deals");

        return "deal";
    }

    @PostMapping("/{id}/confirm")
    public String confirmDeal(@PathVariable Long id,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {

        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            Long userId = ((User) auth.getPrincipal()).getId();
            dealService.confirmDeal(id, userId);
            redirectAttributes.addFlashAttribute("success", "Deal confirmed!");
        } catch (Exception e) {
            log.error("Failed to confirm deal #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/deals/" + id;
    }

    @GetMapping
    public String myDeals(Authentication auth, Model model) {

        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();
        List<Deal> deals = dealService.getUserDeals(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("deals", deals);
        model.addAttribute("active", "deals");

        return "my-deals";
    }
}