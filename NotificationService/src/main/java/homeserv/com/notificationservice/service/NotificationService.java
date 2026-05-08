package homeserv.com.notificationservice.service;

import homeserv.com.notificationservice.dto.NotificationResponse;
import homeserv.com.notificationservice.entity.Notification;
import homeserv.com.notificationservice.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    /**
     * Create and persist a new notification.
     */
    @Transactional
    public Notification createNotification(String recipientId, String title,
                                           String message, String eventType, Long bookingId) {
        log.info("Creating notification for recipientId={}, eventType={}, bookingId={}",
                recipientId, eventType, bookingId);

        Notification notification = Notification.builder()
                .recipientId(recipientId)
                .title(title)
                .message(message)
                .eventType(eventType)
                .bookingId(bookingId)
                .build();

        notification = notificationRepository.save(notification);
        log.debug("Notification saved: id={}", notification.getId());
        return notification;
    }

    /**
     * Get all notifications for a user, newest first.
     */
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotificationsForUser(String recipientId) {
        log.debug("Fetching all notifications for recipientId={}", recipientId);
        return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId)
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    /**
     * Get only unread notifications for a user, newest first.
     */
    @Transactional(readOnly = true)
    public List<NotificationResponse> getUnreadNotificationsForUser(String recipientId) {
        log.debug("Fetching unread notifications for recipientId={}", recipientId);
        return notificationRepository.findByRecipientIdAndIsReadFalseOrderByCreatedAtDesc(recipientId)
                .stream()
                .map(NotificationResponse::from)
                .toList();
    }

    /**
     * Mark a single notification as read.
     */
    @Transactional
    public NotificationResponse markAsRead(Long notificationId) {
        log.info("Marking notification id={} as read", notificationId);
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new RuntimeException("Notification not found with id: " + notificationId));

        notification.setRead(true);
        notification = notificationRepository.save(notification);
        return NotificationResponse.from(notification);
    }

    /**
     * Mark all notifications for a user as read.
     */
    @Transactional
    public int markAllAsRead(String recipientId) {
        log.info("Marking all notifications as read for recipientId={}", recipientId);
        return notificationRepository.markAllAsReadByRecipientId(recipientId);
    }

    /**
     * Delete a notification.
     */
    @Transactional
    public void deleteNotification(Long notificationId) {
        log.info("Deleting notification id={}", notificationId);
        if (!notificationRepository.existsById(notificationId)) {
            throw new RuntimeException("Notification not found with id: " + notificationId);
        }
        notificationRepository.deleteById(notificationId);
    }
}
