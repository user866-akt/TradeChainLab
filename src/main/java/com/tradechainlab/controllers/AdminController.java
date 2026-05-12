package com.tradechainlab.controllers;

import com.tradechainlab.models.*;
import com.tradechainlab.services.AdminService;
import com.tradechainlab.services.CloudinaryService;
import com.tradechainlab.services.CurrencyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);
    private final AdminService adminService;
    private final CurrencyService currencyService;
    private final CloudinaryService cloudinaryService;

    public AdminController(AdminService adminService, CurrencyService currencyService, CloudinaryService cloudinaryService) {
        this.adminService = adminService;
        this.currencyService = currencyService;
        this.cloudinaryService = cloudinaryService;
    }

    private User getCurrentUser(Authentication auth) {
        return (User) auth.getPrincipal();
    }

    @GetMapping
    public String dashboard(Authentication auth, Model model) {
        User admin = getCurrentUser(auth);
        Map<String, Object> stats = adminService.getDashboardStats();

        model.addAttribute("user", admin);
        model.addAttribute("username", admin.getUsername());
        model.addAttribute("stats", stats);
        model.addAttribute("openDisputes", adminService.getOpenDisputes());
        model.addAttribute("active", "admin");

        return "admin-dashboard";
    }

    @GetMapping("/users")
    public String listUsers(Authentication auth, Model model) {
        User admin = getCurrentUser(auth);
        List<User> users = adminService.getAllUsers();

        model.addAttribute("user", admin);
        model.addAttribute("username", admin.getUsername());
        model.addAttribute("users", users);
        model.addAttribute("active", "admin-users");

        return "admin-users";
    }

    @GetMapping("/users/{id}")
    public String viewUser(@PathVariable Long id, Authentication auth, Model model) {
        User admin = getCurrentUser(auth);
        User targetUser = adminService.getUserById(id);

        model.addAttribute("user", admin);
        model.addAttribute("username", admin.getUsername());
        model.addAttribute("targetUser", targetUser);
        model.addAttribute("active", "admin-users");

        return "admin-user-detail";
    }

    @PostMapping("/users/{id}/toggle-lock")
    public String toggleUserLock(@PathVariable Long id, Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        try {
            adminService.toggleUserLock(id);
            redirectAttributes.addFlashAttribute("success", "User lock status changed");
        } catch (Exception e) {
            log.error("Failed to toggle lock for user #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @PostMapping("/users/{id}/change-role")
    public String changeUserRole(@PathVariable Long id,
                                 @RequestParam String role,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        try {
            adminService.changeUserRole(id, role);
            redirectAttributes.addFlashAttribute("success", "User role changed to: " + role);
        } catch (Exception e) {
            log.error("Failed to change role for user #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users/" + id;
    }

    @GetMapping("/deals")
    public String listDeals(@RequestParam(required = false) String status,
                            Authentication auth, Model model) {
        User admin = getCurrentUser(auth);
        List<Deal> deals = adminService.getAllDeals();

        if (status != null && !status.isEmpty()) {
            deals = deals.stream()
                    .filter(d -> d.getStatus().name().equals(status))
                    .toList();
        }

        model.addAttribute("user", admin);
        model.addAttribute("username", admin.getUsername());
        model.addAttribute("deals", deals);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("active", "admin-deals");

        return "admin-deals";
    }

    @GetMapping("/disputes")
    public String listDisputes(Authentication auth, Model model) {
        User admin = getCurrentUser(auth);
        List<Dispute> disputes = adminService.getAllDisputes();

        model.addAttribute("user", admin);
        model.addAttribute("username", admin.getUsername());
        model.addAttribute("disputes", disputes);
        model.addAttribute("active", "admin-disputes");

        return "admin-disputes";
    }

    @GetMapping("/disputes/{id}")
    public String viewDispute(@PathVariable Long id, Authentication auth, Model model) {
        User admin = getCurrentUser(auth);
        Dispute dispute = adminService.getDisputeById(id);

        model.addAttribute("user", admin);
        model.addAttribute("username", admin.getUsername());
        model.addAttribute("dispute", dispute);
        model.addAttribute("deal", dispute.getDeal());
        model.addAttribute("active", "admin-disputes");

        return "admin-dispute-detail";
    }

    @PostMapping("/disputes/{id}/resolve")
    public String resolveDispute(@PathVariable Long id,
                                 @RequestParam String resolution,
                                 @RequestParam String adminComment,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        User admin = getCurrentUser(auth);

        try {
            adminService.resolveDispute(id, resolution, adminComment, admin.getId());
            redirectAttributes.addFlashAttribute("success",
                    "Dispute #" + id + " resolved: " + resolution);
        } catch (Exception e) {
            log.error("Failed to resolve dispute #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/disputes";
    }

    @GetMapping("/currencies")
    public String listCurrencies(Authentication auth, Model model) {
        User admin = getCurrentUser(auth);
        List<Currency> currencies = currencyService.findAll();

        model.addAttribute("user", admin);
        model.addAttribute("username", admin.getUsername());
        model.addAttribute("currencies", currencies);
        model.addAttribute("active", "admin-currencies");

        return "admin-currencies";
    }

    @GetMapping("/currencies/new")
    public String newCurrencyForm(Authentication auth, Model model) {
        User admin = getCurrentUser(auth);

        model.addAttribute("user", admin);
        model.addAttribute("username", admin.getUsername());
        model.addAttribute("currency", new Currency());
        model.addAttribute("isEdit", false);
        model.addAttribute("active", "admin-currencies");

        return "admin-currency-form";
    }

    @PostMapping("/currencies")
    public String createCurrency(@RequestParam String code,
                                 @RequestParam String name,
                                 @RequestParam String type,
                                 @RequestParam(required = false) MultipartFile iconFile,
                                 @RequestParam(required = false, defaultValue = "0.000001") BigDecimal minAmount,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        try {
            String iconUrl = null;
            if (iconFile != null && !iconFile.isEmpty()) {
                Map uploadResult = cloudinaryService.upload(iconFile);
                iconUrl = (String) uploadResult.get("secure_url");
            }
            currencyService.create(code, name, type, iconUrl, minAmount);
            redirectAttributes.addFlashAttribute("success", "Currency " + code + " created");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/currencies";
    }

    @GetMapping("/currencies/{id}/edit")
    public String editCurrencyForm(@PathVariable Long id, Authentication auth, Model model) {
        User admin = getCurrentUser(auth);
        Currency currency = currencyService.findById(id)
                .orElseThrow(() -> new RuntimeException("Currency not found"));

        model.addAttribute("user", admin);
        model.addAttribute("username", admin.getUsername());
        model.addAttribute("currency", currency);
        model.addAttribute("isEdit", true);
        model.addAttribute("active", "admin-currencies");

        return "admin-currency-form";
    }

    @PostMapping("/currencies/{id}")
    public String updateCurrency(@PathVariable Long id,
                                 @RequestParam String code,
                                 @RequestParam String name,
                                 @RequestParam String type,
                                 @RequestParam(required = false) MultipartFile iconFile,
                                 @RequestParam(required = false, defaultValue = "0.000001") BigDecimal minAmount,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        try {
            String iconUrl = null;
            if (iconFile != null && !iconFile.isEmpty()) {
                Map uploadResult = cloudinaryService.upload(iconFile);
                iconUrl = (String) uploadResult.get("secure_url");
            }
            currencyService.update(id, code, name, type, iconUrl, minAmount);
            redirectAttributes.addFlashAttribute("success", "Currency updated");
        } catch (Exception e) {
            log.error("Failed to update currency #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/currencies";
    }

    @PostMapping("/currencies/{id}/delete")
    public String deleteCurrency(@PathVariable Long id,
                                 Authentication auth,
                                 RedirectAttributes redirectAttributes) {
        try {
            currencyService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Currency deleted");
        } catch (Exception e) {
            log.error("Failed to delete currency #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/currencies";
    }
}