package homeserv.com.notificationservice.messaging;

import homeserv.com.notificationservice.dto.BookingEventMessage;
import homeserv.com.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumes RabbitMQ events published by the BookingService
 * and creates notifications for the appropriate users.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class BookingEventConsumer {

    private final NotificationService notificationService;

    /**
     * Booking confirmed — notify both customer and service provider.
     */
    @RabbitListener(queues = "booking.confirmation.queue")
    public void onBookingConfirmed(BookingEventMessage event) {
        log.info("Received booking.confirmed event: bookingId={}, customerId={}, providerId={}",
                event.getBookingId(), event.getCustomerId(), event.getProviderId());

        try {
            // Notify Customer
            notificationService.createNotification(
                    event.getCustomerId(),
                    "Booking Confirmed",
                    "Your booking #" + event.getBookingId() + " for " + event.getCategory()
                            + " has been confirmed. Service date: " + event.getServiceDate()
                            + ". Amount: $" + event.getAmount(),
                    "booking.confirmed",
                    event.getBookingId()
            );

            // Notify Service Provider
            if (event.getProviderId() != null && !event.getProviderId().isBlank()) {
                notificationService.createNotification(
                        event.getProviderId(),
                        "New Booking Received",
                        "You received a new booking #" + event.getBookingId() + " for " + event.getCategory()
                                + ". Customer: " + event.getCustomerName()
                                + ". Service date: " + event.getServiceDate()
                                + ". Amount: $" + event.getAmount(),
                        "booking.confirmed",
                        event.getBookingId()
                );
            }

            log.info("Notifications created for booking confirmation: bookingId={}", event.getBookingId());
        } catch (Exception e) {
            log.error("Failed to process booking.confirmed event: bookingId={}", event.getBookingId(), e);
        }
    }

    /**
     * Booking rejected — notify customer only.
     */
    @RabbitListener(queues = "booking.rejection.queue")
    public void onBookingRejected(BookingEventMessage event) {
        log.info("Received booking.rejected event: bookingId={}, customerId={}",
                event.getBookingId(), event.getCustomerId());

        try {
            String reason = event.getMessage() != null ? event.getMessage()
                    : "Booking request rejected due to insufficient balance or unavailable offer.";

            notificationService.createNotification(
                    event.getCustomerId(),
                    "Booking Rejected",
                    "Your booking #" + event.getBookingId() + " has been rejected. Reason: " + reason,
                    "booking.rejected",
                    event.getBookingId()
            );

            log.info("Notification created for booking rejection: bookingId={}", event.getBookingId());
        } catch (Exception e) {
            log.error("Failed to process booking.rejected event: bookingId={}", event.getBookingId(), e);
        }
    }

    /**
     * Payment failed — notify admin (recipientId set by BookingService producer).
     */
    @RabbitListener(queues = "payment.failed.queue")
    public void onPaymentFailed(BookingEventMessage event) {
        log.info("Received PaymentFailed event: bookingId={}, recipientId={}",
                event.getBookingId(), event.getRecipientId());

        try {
            String recipientId = event.getRecipientId();
            if (recipientId == null || recipientId.isBlank()) {
                log.warn("No recipientId in PaymentFailed event for bookingId={}. Skipping.", event.getBookingId());
                return;
            }

            notificationService.createNotification(
                    recipientId,
                    "Payment Failed",
                    "Payment failed for booking #" + event.getBookingId()
                            + " (Customer: " + event.getCustomerName() + ")."
                            + " Insufficient wallet balance.",
                    "PaymentFailed",
                    event.getBookingId()
            );

            log.info("Admin notification created for payment failure: bookingId={}, adminId={}",
                    event.getBookingId(), recipientId);
        } catch (Exception e) {
            log.error("Failed to process PaymentFailed event: bookingId={}", event.getBookingId(), e);
        }
    }

    /**
     * Service request matched — notify matching service provider.
     */
    @RabbitListener(queues = "service.request.match.queue")
    public void onServiceRequestMatched(BookingEventMessage event) {
        log.info("Received service.request.matched event: providerId={}, category={}",
                event.getProviderId(), event.getCategory());

        try {
            String notificationMessage = event.getMessage() != null ? event.getMessage()
                    : "A customer request matches your offer for " + event.getCategory() + ".";

            notificationService.createNotification(
                    event.getProviderId(),
                    "New Service Request Match",
                    notificationMessage,
                    "service.request.matched",
                    event.getBookingId()
            );

            log.info("Notification created for service request match: providerId={}", event.getProviderId());
        } catch (Exception e) {
            log.error("Failed to process service.request.matched event: providerId={}", event.getProviderId(), e);
        }
    }
}
