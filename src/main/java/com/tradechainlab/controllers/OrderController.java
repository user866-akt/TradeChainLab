package com.tradechainlab.controllers;

import com.tradechainlab.dto.OrderDto;
import com.tradechainlab.models.Currency;
import com.tradechainlab.models.ExchangeOrder;
import com.tradechainlab.models.User;
import com.tradechainlab.models.enums.OrderStatus;
import com.tradechainlab.repositories.CurrencyRepository;
import com.tradechainlab.services.ExchangeRateService;
import com.tradechainlab.services.OrderService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/orders")
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(OrderController.class);

    private final OrderService orderService;
    private final CurrencyRepository currencyRepository;
    private final ExchangeRateService exchangeRateService;

    public OrderController(OrderService orderService,
                           CurrencyRepository currencyRepository,
                           ExchangeRateService exchangeRateService) {
        this.orderService = orderService;
        this.currencyRepository = currencyRepository;
        this.exchangeRateService = exchangeRateService;
    }

    @GetMapping
    public String orderBook(@RequestParam(required = false) String sellCurrency,
                            @RequestParam(required = false) String buyCurrency,
                            Authentication auth,
                            Model model) {
        User user = null;
        Long userId = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User u) {
            user = u;
            userId = user.getId();
            model.addAttribute("user", user);
            model.addAttribute("username", user.getUsername());
        }

        List<ExchangeOrder> orders;

        Long sellCurrencyId = null;
        Long buyCurrencyId = null;

        if (sellCurrency != null && !sellCurrency.isEmpty()) {
            sellCurrencyId = currencyRepository.findByCode(sellCurrency.toUpperCase())
                    .map(Currency::getId)
                    .orElse(null);
        }

        if (buyCurrency != null && !buyCurrency.isEmpty()) {
            buyCurrencyId = currencyRepository.findByCode(buyCurrency.toUpperCase())
                    .map(Currency::getId)
                    .orElse(null);
        }
        if (sellCurrencyId != null || buyCurrencyId != null) {
            orders = orderService.findFilteredOrders(
                    sellCurrencyId,
                    buyCurrencyId,
                    OrderStatus.ACTIVE,
                    null
            );
        } else {
            orders = orderService.getActiveOrders();
        }

        model.addAttribute("orders", orders);
        model.addAttribute("currencies", currencyRepository.findAll());
        model.addAttribute("selectedSell", sellCurrency);
        model.addAttribute("selectedBuy", buyCurrency);
        model.addAttribute("active", "orders");

        return "orders";
    }

    @GetMapping("/new")
    public String newOrderForm(@RequestParam(required = false) String sellCurrency,
                               @RequestParam(required = false) String buyCurrency,
                               Authentication auth,
                               Model model) {

        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();
        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());

        OrderDto dto = new OrderDto();
        if (sellCurrency != null) dto.setSellCurrencyCode(sellCurrency);
        if (buyCurrency != null) dto.setBuyCurrencyCode(buyCurrency);

        model.addAttribute("orderDto", dto);
        model.addAttribute("currencies", currencyRepository.findAll());
        model.addAttribute("active", "orders");

        return "order-new";
    }

    @PostMapping
    public String createOrder(@Valid @ModelAttribute("orderDto") OrderDto dto,
                              BindingResult result,
                              Authentication auth,
                              Model model,
                              RedirectAttributes redirectAttributes) {

        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        if (result.hasErrors()) {
            model.addAttribute("currencies", currencyRepository.findAll());
            return "order-new";
        }

        try {
            Long userId = ((User) auth.getPrincipal()).getId();
            ExchangeOrder order = orderService.createOrder(userId, dto);
            redirectAttributes.addFlashAttribute("success",
                    "Order created! Sell " + dto.getSellAmount() + " " +
                            dto.getSellCurrencyCode() + " for " + dto.getBuyCurrencyCode());
            return "redirect:/orders";
        } catch (Exception e) {
            log.error("Failed to create order: {}", e.getMessage());
            model.addAttribute("error", e.getMessage());
            model.addAttribute("currencies", currencyRepository.findAll());
            return "order-new";
        }
    }

    @GetMapping("/{id}")
    public String viewOrder(@PathVariable Long id,
                            Authentication auth,
                            Model model) {

        User user = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof User u) {
            user = u;
            model.addAttribute("user", user);
            model.addAttribute("username", user.getUsername());
        }

        List<ExchangeOrder> allActive = orderService.getActiveOrders();
        ExchangeOrder order = allActive.stream()
                .filter(o -> o.getId().equals(id))
                .findFirst()
                .orElse(null);

        if (order == null) {
            model.addAttribute("error", "Order not found or no longer active");
            model.addAttribute("active", "orders");
            return "orders";
        }

        model.addAttribute("order", order);
        model.addAttribute("isOwner", user != null && order.getSeller().getId().equals(user.getId()));
        model.addAttribute("active", "orders");

        return "order-detail";
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id,
                              Authentication auth,
                              RedirectAttributes redirectAttributes) {

        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        try {
            Long userId = ((User) auth.getPrincipal()).getId();
            orderService.cancelOrder(id, userId);
            redirectAttributes.addFlashAttribute("success", "Order cancelled successfully");
        } catch (Exception e) {
            log.error("Failed to cancel order #{}: {}", id, e.getMessage());
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/orders";
    }

    @GetMapping("/api/rate")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getRecommendedRate(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam(required = false) BigDecimal amount) {

        try {
            BigDecimal rate = exchangeRateService.getRate(from, to);
            Map<String, Object> response = new java.util.HashMap<>();
            response.put("from", from);
            response.put("to", to);
            response.put("rate", rate);

            if (amount != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal converted = amount.multiply(rate).setScale(8, java.math.RoundingMode.HALF_UP);
                response.put("amount", amount);
                response.put("converted", converted);
            }

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/my")
    public String myOrders(Authentication auth, Model model) {

        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();
        List<ExchangeOrder> userOrders = orderService.getUserOrders(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("orders", userOrders);
        model.addAttribute("active", "my-orders");

        return "my-orders";
    }
}