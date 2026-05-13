package com.tradechainlab.controllers;

import com.tradechainlab.models.Deal;
import com.tradechainlab.models.Dispute;
import com.tradechainlab.models.User;
import com.tradechainlab.models.enums.DealStatus;
import com.tradechainlab.models.enums.DisputeStatus;
import com.tradechainlab.repositories.DealRepository;
import com.tradechainlab.repositories.DisputeRepository;
import com.tradechainlab.repositories.UserRepository;
import com.tradechainlab.services.DealService;
import com.tradechainlab.services.NotificationService;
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
    private final DealRepository dealRepository;
    private final DisputeRepository disputeRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public DealController(DealService dealService,
                          DealRepository dealRepository,
                          DisputeRepository disputeRepository,
                          UserRepository userRepository,
                          NotificationService notificationService) {
        this.dealService = dealService;
        this.dealRepository = dealRepository;
        this.disputeRepository = disputeRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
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

    @PostMapping("/{id}/dispute")
    public String openDispute(@PathVariable Long id,
                              @RequestParam String reason,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {

        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            Long userId = ((User) auth.getPrincipal()).getId();
            Deal deal = dealService.getDeal(id);

            if (!deal.getBuyer().getId().equals(userId) && !deal.getSeller().getId().equals(userId)) {
                throw new SecurityException("You are not a participant of this deal");
            }

            Dispute existingDispute = disputeRepository.findByDeal(deal).orElse(null);
            if (existingDispute != null) {
                if (existingDispute.isOpen()) {
                    redirectAttributes.addFlashAttribute("error", "Dispute is already open for this deal.");
                    return "redirect:/deals/" + id;
                } else {
                    disputeRepository.delete(existingDispute);
                }
            }

            User openedBy = userRepository.findById(userId).orElseThrow();

            Dispute dispute = Dispute.builder()
                    .deal(deal)
                    .openedBy(openedBy)
                    .reason(reason)
                    .status(DisputeStatus.OPEN)
                    .build();

            dispute = disputeRepository.save(dispute);
            deal.setStatus(DealStatus.DISPUTED);
            dealRepository.save(deal);
            notificationService.onDealDisputed(dispute);

            redirectAttributes.addFlashAttribute("success", "Dispute opened. Admin will review it shortly.");
        } catch (Exception e) {
            log.error("Failed to open dispute for deal #{}: {}", id, e.getMessage());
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