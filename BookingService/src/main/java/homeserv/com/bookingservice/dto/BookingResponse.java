package homeserv.com.bookingservice.dto;

import homeserv.com.bookingservice.entities.Booking;
import homeserv.com.bookingservice.entities.BookingStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class BookingResponse {

    private Long id;
    private String customerId;
    private String customerName;
    private Long offerId;
    private String providerId;
    private String providerName;
    private String category;
    private LocalDate serviceDate;
    private BigDecimal amount;
    private BookingStatus status;
    private Long serviceRequestId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public BookingResponse() {}

    public static BookingResponse fromEntity(Booking b) {
        BookingResponse r = new BookingResponse();
        r.id               = b.getId();
        r.customerId       = b.getCustomerId();
        r.customerName     = b.getCustomerName();
        r.offerId          = b.getOfferId();
        r.providerId       = b.getProviderId();
        r.providerName     = b.getProviderName();
        r.category         = b.getCategory();
        r.serviceDate      = b.getServiceDate();
        r.amount           = b.getAmount();
        r.status           = b.getStatus();
        r.serviceRequestId = b.getServiceRequestId();
        r.createdAt        = b.getCreatedAt();
        r.updatedAt        = b.getUpdatedAt();
        return r;
    }

    // ── Getters & Setters ──
    public Long getId()                                    { return id; }
    public void setId(Long id)                             { this.id = id; }

    public String getCustomerId()                          { return customerId; }
    public void setCustomerId(String customerId)           { this.customerId = customerId; }

    public String getCustomerName()                        { return customerName; }
    public void setCustomerName(String customerName)       { this.customerName = customerName; }

    public Long getOfferId()                               { return offerId; }
    public void setOfferId(Long offerId)                   { this.offerId = offerId; }

    public String getProviderId()                          { return providerId; }
    public void setProviderId(String providerId)           { this.providerId = providerId; }

    public String getProviderName()                        { return providerName; }
    public void setProviderName(String providerName)       { this.providerName = providerName; }

    public String getCategory()                            { return category; }
    public void setCategory(String category)               { this.category = category; }

    public LocalDate getServiceDate()                      { return serviceDate; }
    public void setServiceDate(LocalDate serviceDate)      { this.serviceDate = serviceDate; }

    public BigDecimal getAmount()                          { return amount; }
    public void setAmount(BigDecimal amount)               { this.amount = amount; }

    public BookingStatus getStatus()                       { return status; }
    public void setStatus(BookingStatus status)            { this.status = status; }

    public Long getServiceRequestId()                             { return serviceRequestId; }
    public void setServiceRequestId(Long serviceRequestId)        { this.serviceRequestId = serviceRequestId; }

    public LocalDateTime getCreatedAt()                    { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)      { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt()                    { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)      { this.updatedAt = updatedAt; }
}
