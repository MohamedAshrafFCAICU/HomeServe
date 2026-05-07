package homeserv.com.bookingservice.entities;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "customer_id", nullable = false)
    private String customerId;

    @Column(name = "customer_name")
    private String customerName;

    @Column(name = "offer_id", nullable = false)
    private Long offerId;

    @Column(name = "provider_id", nullable = false)
    private String providerId;

    @Column(name = "provider_name")
    private String providerName;

    @Column(name = "category")
    private String category;

    @Column(name = "service_date")
    private LocalDate serviceDate;

    @Column(name = "amount", precision = 10, scale = 2, nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private BookingStatus status;

    @Column(name = "service_request_id")
    private Long serviceRequestId;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
        if (this.status == null)
            this.status = BookingStatus.PENDING;
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Long getId()                              { return id; }

    public String getCustomerId()                    { return customerId; }
    public void setCustomerId(String customerId)     { this.customerId = customerId; }

    public String getCustomerName()                  { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public Long getOfferId()                         { return offerId; }
    public void setOfferId(Long offerId)             { this.offerId = offerId; }

    public String getProviderId()                    { return providerId; }
    public void setProviderId(String providerId)     { this.providerId = providerId; }

    public String getProviderName()                  { return providerName; }
    public void setProviderName(String providerName) { this.providerName = providerName; }

    public String getCategory()                      { return category; }
    public void setCategory(String category)         { this.category = category; }

    public LocalDate getServiceDate()                { return serviceDate; }
    public void setServiceDate(LocalDate serviceDate){ this.serviceDate = serviceDate; }

    public BigDecimal getAmount()                    { return amount; }
    public void setAmount(BigDecimal amount)         { this.amount = amount; }

    public BookingStatus getStatus()                 { return status; }
    public void setStatus(BookingStatus status)      { this.status = status; }

    public Long getServiceRequestId()                       { return serviceRequestId; }
    public void setServiceRequestId(Long serviceRequestId)  { this.serviceRequestId = serviceRequestId; }

    public LocalDateTime getCreatedAt()              { return createdAt; }
    public LocalDateTime getUpdatedAt()              { return updatedAt; }
}