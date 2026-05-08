package homeserv.com.notificationservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Mirrors BookingService's BookingEventMessage for RabbitMQ deserialization.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class BookingEventMessage {

    private Long bookingId;
    private String customerId;
    private String customerName;
    private String providerId;
    private String providerName;
    private Long offerId;
    private String category;
    private BigDecimal amount;
    private LocalDate serviceDate;
    private String status;
    private String eventType;
    private String message;
    private LocalDateTime timestamp;
    private String recipientId;
}
