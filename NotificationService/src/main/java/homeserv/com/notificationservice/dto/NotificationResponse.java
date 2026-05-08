package homeserv.com.notificationservice.dto;

import homeserv.com.notificationservice.entity.Notification;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {

    private Long id;
    private String recipientId;
    private String title;
    private String message;
    private String eventType;
    private Long bookingId;
    private boolean isRead;
    private LocalDateTime createdAt;

    public static NotificationResponse from(Notification n) {
        return new NotificationResponse(
                n.getId(),
                n.getRecipientId(),
                n.getTitle(),
                n.getMessage(),
                n.getEventType(),
                n.getBookingId(),
                n.isRead(),
                n.getCreatedAt()
        );
    }
}
