package com.example.online_couse_management.controller;

import com.example.online_couse_management.entity.Notification;
import com.example.online_couse_management.entity.NotificationType;
import com.example.online_couse_management.entity.Role;
import com.example.online_couse_management.security.AuthorizationService;
import com.example.online_couse_management.service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final AuthorizationService authz;

    public NotificationController(NotificationService notificationService, AuthorizationService authz) {
        this.notificationService = notificationService;
        this.authz = authz;
    }

    // Get notifications for user by email (owner or admin)
    @GetMapping("/user/{email}")
    public ResponseEntity<List<Notification>> getUserNotifications(@PathVariable String email) {
        authz.requireSelfEmailOrAdmin(email);
        return ResponseEntity.ok(notificationService.getNotificationsForUser(email));
    }

    // Get unread notifications (owner or admin)
    @GetMapping("/user/{email}/unread")
    public ResponseEntity<List<Notification>> getUnreadNotifications(@PathVariable String email) {
        authz.requireSelfEmailOrAdmin(email);
        return ResponseEntity.ok(notificationService.getUnreadNotificationsForUser(email));
    }

    // Mark notification as read (owner or admin)
    @PutMapping("/{id}/read")
    public ResponseEntity<Notification> markAsRead(@PathVariable Long id) {
        authz.requireNotificationOwnerOrAdmin(id);
        return ResponseEntity.ok(notificationService.markAsRead(id));
    }

    // Requirement: Reminds students of pending or upcoming coursework (Instructor / Admin only)
    @PostMapping("/reminders/send-pending-coursework")
    public ResponseEntity<List<Notification>> triggerPendingCourseworkReminders() {
        authz.requireInstructorOrAdmin();
        List<Notification> reminders = notificationService.sendPendingCourseworkReminders();
        return ResponseEntity.ok(reminders);
    }

    // Send custom alert/notification (Instructor / Admin only)
    @PostMapping("/send")
    public ResponseEntity<Notification> sendNotification(
            @RequestParam String recipientEmail,
            @RequestParam String role,
            @RequestParam String title,
            @RequestParam String message,
            @RequestParam(defaultValue = "GENERAL") NotificationType type) {
        authz.requireInstructorOrAdmin();
        Role userRole = role.toUpperCase().contains("INSTRUCTOR") ? Role.ROLE_INSTRUCTOR : Role.ROLE_STUDENT;
        Notification notification = notificationService.createNotification(recipientEmail, userRole, title, message, type);
        return ResponseEntity.ok(notification);
    }
}
