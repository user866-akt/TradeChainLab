package com.tradechainlab.controllers;

import com.tradechainlab.models.Notification;
import com.tradechainlab.models.User;
import com.tradechainlab.services.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public String listNotifications(Authentication auth, Model model) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();
        List<Notification> notifications = notificationService.getUserNotifications(user.getId());

        model.addAttribute("user", user);
        model.addAttribute("username", user.getUsername());
        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", notificationService.getUnreadCount(user.getId()));
        model.addAttribute("active", "notifications");
        model.addAttribute("today", java.time.LocalDate.now());
        model.addAttribute("yesterday", java.time.LocalDate.now().minusDays(1));

        return "notifications";
    }

    @GetMapping("/api/unread-count")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUnreadCount(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        try {
            User user = (User) auth.getPrincipal();
            long count = notificationService.getUnreadCount(user.getId());
            List<Notification> latest = notificationService.getLatestNotifications(user.getId(), 5);

            return ResponseEntity.ok(Map.of(
                    "count", count,
                    "latest", latest.stream().map(n -> Map.of(
                            "id", n.getId(),
                            "title", n.getTitle(),
                            "message", n.getMessage(),
                            "type", n.getType().name(),
                            "createdAt", n.getCreatedAt().toString(),
                            "isRead", n.getIsRead()
                    )).toList()
            ));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", "Failed to load notifications"));
        }
    }

    @PostMapping("/{id}/read")
    @ResponseBody
    public ResponseEntity<Void> markAsRead(@PathVariable Long id, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        User user = (User) auth.getPrincipal();
        notificationService.markAsRead(id, user.getId());
        return ResponseEntity.ok().build();
    }

    @PostMapping("/read-all")
    public String markAllAsRead(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return "redirect:/login";
        }

        User user = (User) auth.getPrincipal();
        notificationService.markAllAsRead(user.getId());
        return "redirect:/notifications";
    }

    @DeleteMapping("/{id}")
    @ResponseBody
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id, Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            return ResponseEntity.status(401).build();
        }

        User user = (User) auth.getPrincipal();
        notificationService.deleteNotification(id, user.getId());
        return ResponseEntity.ok().build();
    }
}