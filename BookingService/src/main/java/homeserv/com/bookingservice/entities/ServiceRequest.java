package homeserv.com.bookingservice.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "service_requests")
public class ServiceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "category", nullable = false)
    private String category;

    @Column(name = "max_price", precision = 10, scale = 2, nullable = false)
    private BigDecimal maxPrice;

    @Column(name = "required_date", nullable = false)
    private LocalDate requiredDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private ServiceRequestStatus status;

    @Column(name = "matched_offer_id")
    private Long matchedOfferId;

    @Column(name = "matched_provider_id")
    private String matchedProviderId;

    @Column(name = "matched_provider_name")
    private String matchedProviderName;

    @Column(name = "booking_id")
    private Long bookingId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null)
            this.status = ServiceRequestStatus.OPEN;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId()                                        { return id; }

    public String getCustomerId()                              { return customerId; }
    public void setCustomerId(String customerId)               { this.customerId = customerId; }

    public String getCustomerName()                            { return customerName; }
    public void setCustomerName(String customerName)           { this.customerName = customerName; }

    public String getCategory()                                { return category; }
    public void setCategory(String category)                   { this.category = category; }

    public BigDecimal getMaxPrice()                            { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice)               { this.maxPrice = maxPrice; }

    public LocalDate getRequiredDate()                         { return requiredDate; }
    public void setRequiredDate(LocalDate requiredDate)        { this.requiredDate = requiredDate; }

    public ServiceRequestStatus getStatus()                    { return status; }
    public void setStatus(ServiceRequestStatus status)         { this.status = status; }

    public Long getMatchedOfferId()                            { return matchedOfferId; }
    public void setMatchedOfferId(Long matchedOfferId)         { this.matchedOfferId = matchedOfferId; }

    public String getMatchedProviderId()                       { return matchedProviderId; }
    public void setMatchedProviderId(String matchedProviderId) { this.matchedProviderId = matchedProviderId; }

    public String getMatchedProviderName()                          { return matchedProviderName; }
    public void setMatchedProviderName(String matchedProviderName)  { this.matchedProviderName = matchedProviderName; }

    public Long getBookingId()                                 { return bookingId; }
    public void setBookingId(Long bookingId)                   { this.bookingId = bookingId; }

    public LocalDateTime getCreatedAt()                        { return createdAt; }
    public LocalDateTime getUpdatedAt()                        { return updatedAt; }
}