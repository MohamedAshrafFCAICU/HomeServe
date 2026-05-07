package homeserv.com.bookingservice.dto;

import homeserv.com.bookingservice.entities.ServiceRequest;
import homeserv.com.bookingservice.entities.ServiceRequestStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class ServiceRequestResponse {

    private Long id;
    private String customerId;
    private String customerName;
    private String category;
    private BigDecimal maxPrice;
    private LocalDate requiredDate;
    private ServiceRequestStatus status;
    private Long matchedOfferId;
    private String matchedProviderId;
    private String matchedProviderName;
    private Long bookingId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public ServiceRequestResponse() {}

    public static ServiceRequestResponse fromEntity(ServiceRequest sr) {
        ServiceRequestResponse r = new ServiceRequestResponse();
        r.id                  = sr.getId();
        r.customerId          = sr.getCustomerId();
        r.customerName        = sr.getCustomerName();
        r.category            = sr.getCategory();
        r.maxPrice            = sr.getMaxPrice();
        r.requiredDate        = sr.getRequiredDate();
        r.status              = sr.getStatus();
        r.matchedOfferId      = sr.getMatchedOfferId();
        r.matchedProviderId   = sr.getMatchedProviderId();
        r.matchedProviderName = sr.getMatchedProviderName();
        r.bookingId           = sr.getBookingId();
        r.createdAt           = sr.getCreatedAt();
        r.updatedAt           = sr.getUpdatedAt();
        return r;
    }

    // ── Getters & Setters ──
    public Long getId()                                              { return id; }
    public void setId(Long id)                                       { this.id = id; }

    public String getCustomerId()                                    { return customerId; }
    public void setCustomerId(String customerId)                     { this.customerId = customerId; }

    public String getCustomerName()                                  { return customerName; }
    public void setCustomerName(String customerName)                 { this.customerName = customerName; }

    public String getCategory()                                      { return category; }
    public void setCategory(String category)                         { this.category = category; }

    public BigDecimal getMaxPrice()                                  { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice)                     { this.maxPrice = maxPrice; }

    public LocalDate getRequiredDate()                               { return requiredDate; }
    public void setRequiredDate(LocalDate requiredDate)              { this.requiredDate = requiredDate; }

    public ServiceRequestStatus getStatus()                          { return status; }
    public void setStatus(ServiceRequestStatus status)               { this.status = status; }

    public Long getMatchedOfferId()                                  { return matchedOfferId; }
    public void setMatchedOfferId(Long matchedOfferId)               { this.matchedOfferId = matchedOfferId; }

    public String getMatchedProviderId()                             { return matchedProviderId; }
    public void setMatchedProviderId(String matchedProviderId)       { this.matchedProviderId = matchedProviderId; }

    public String getMatchedProviderName()                                 { return matchedProviderName; }
    public void setMatchedProviderName(String matchedProviderName)         { this.matchedProviderName = matchedProviderName; }

    public Long getBookingId()                                       { return bookingId; }
    public void setBookingId(Long bookingId)                         { this.bookingId = bookingId; }

    public LocalDateTime getCreatedAt()                              { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt)                { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt()                              { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt)                { this.updatedAt = updatedAt; }
}
