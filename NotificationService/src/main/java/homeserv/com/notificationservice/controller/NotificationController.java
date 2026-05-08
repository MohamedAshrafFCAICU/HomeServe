package homeserv.com.notificationservice.controller;

import homeserv.com.notificationservice.dto.NotificationResponse;
import homeserv.com.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    /**
     * Get all notifications for a user, newest first.
     * GET /api/notifications/user/{recipientId}
     */
    @GetMapping("/user/{recipientId}")
    public ResponseEntity<List<NotificationResponse>> getUserNotifications(
            @PathVariable String recipientId) {

        log.info("GET /api/notifications/user/{}", recipientId);
        List<NotificationResponse> notifications = notificationService.getNotificationsForUser(recipientId);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Get unread notifications for a user.
     * GET /api/notifications/user/{recipientId}/unread
     */
    @GetMapping("/user/{recipientId}/unread")
    public ResponseEntity<List<NotificationResponse>> getUnreadNotifications(
            @PathVariable String recipientId) {

        log.info("GET /api/notifications/user/{}/unread", recipientId);
        List<NotificationResponse> notifications = notificationService.getUnreadNotificationsForUser(recipientId);
        return ResponseEntity.ok(notifications);
    }

    /**
     * Mark a single notification as read.
     * PATCH /api/notifications/{notificationId}/read
     */
    @PatchMapping("/{notificationId}/read")
    public ResponseEntity<NotificationResponse> markAsRead(
            @PathVariable Long notificationId) {

        log.info("PATCH /api/notifications/{}/read", notificationId);
        NotificationResponse response = notificationService.markAsRead(notificationId);
        return ResponseEntity.ok(response);
    }

    /**
     * Mark all notifications for a user as read.
     * PATCH /api/notifications/user/{recipientId}/read-all
     */
    @PatchMapping("/user/{recipientId}/read-all")
    public ResponseEntity<Map<String, Object>> markAllAsRead(
            @PathVariable String recipientId) {

        log.info("PATCH /api/notifications/user/{}/read-all", recipientId);
        int count = notificationService.markAllAsRead(recipientId);
        return ResponseEntity.ok(Map.of(
                "message", "Marked " + count + " notifications as read",
                "updatedCount", count
        ));
    }

    /**
     * Delete a notification.
     * DELETE /api/notifications/{notificationId}
     */
    @DeleteMapping("/{notificationId}")
    public ResponseEntity<Map<String, String>> deleteNotification(
            @PathVariable Long notificationId) {

        log.info("DELETE /api/notifications/{}", notificationId);
        notificationService.deleteNotification(notificationId);
        return ResponseEntity.ok(Map.of("message", "Notification deleted successfully"));
    }
}
