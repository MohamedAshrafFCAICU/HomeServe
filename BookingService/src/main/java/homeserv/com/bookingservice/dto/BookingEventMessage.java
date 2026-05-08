package homeserv.com.bookingservice.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;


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
    private String status;          // "CONFIRMED", "REJECTED", "PAYMENT_FAILED"
    private String eventType;       // "booking.confirmed", "booking.rejected", "PaymentFailed"
    private String message;         // human-readable description
    private LocalDateTime timestamp;
    private String recipientId;     // target user ID for the notification

    public BookingEventMessage() {
        this.timestamp = LocalDateTime.now();
    }

    // ── Getters & Setters ──
    public Long getBookingId()                                 { return bookingId; }
    public void setBookingId(Long bookingId)                   { this.bookingId = bookingId; }

    public String getCustomerId()                              { return customerId; }
    public void setCustomerId(String customerId)               { this.customerId = customerId; }

    public String getCustomerName()                            { return customerName; }
    public void setCustomerName(String customerName)           { this.customerName = customerName; }

    public String getProviderId()                              { return providerId; }
    public void setProviderId(String providerId)               { this.providerId = providerId; }

    public String getProviderName()                            { return providerName; }
    public void setProviderName(String providerName)           { this.providerName = providerName; }

    public Long getOfferId()                                   { return offerId; }
    public void setOfferId(Long offerId)                       { this.offerId = offerId; }

    public String getCategory()                                { return category; }
    public void setCategory(String category)                   { this.category = category; }

    public BigDecimal getAmount()                              { return amount; }
    public void setAmount(BigDecimal amount)                   { this.amount = amount; }

    public LocalDate getServiceDate()                          { return serviceDate; }
    public void setServiceDate(LocalDate serviceDate)          { this.serviceDate = serviceDate; }

    public String getStatus()                                  { return status; }
    public void setStatus(String status)                       { this.status = status; }

    public String getEventType()                               { return eventType; }
    public void setEventType(String eventType)                 { this.eventType = eventType; }

    public String getMessage()                                 { return message; }
    public void setMessage(String message)                     { this.message = message; }

    public LocalDateTime getTimestamp()                         { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp)           { this.timestamp = timestamp; }

    public String getRecipientId()                              { return recipientId; }
    public void setRecipientId(String recipientId)             { this.recipientId = recipientId; }

    @Override
    public String toString() {
        return "BookingEventMessage{" +
                "bookingId=" + bookingId +
                ", customerId='" + customerId + '\'' +
                ", customerName='" + customerName + '\'' +
                ", providerId='" + providerId + '\'' +
                ", offerId=" + offerId +
                ", amount=" + amount +
                ", status='" + status + '\'' +
                ", eventType='" + eventType + '\'' +
                ", message='" + message + '\'' +
                ", timestamp=" + timestamp +
                ", recipientId='" + recipientId + '\'' +
                '}';
    }
}
