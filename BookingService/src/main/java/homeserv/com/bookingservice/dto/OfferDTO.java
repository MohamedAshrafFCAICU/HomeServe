package homeserv.com.bookingservice.dto;

import java.math.BigDecimal;
import java.time.LocalDate;


public class OfferDTO {

    private Long id;
    private String providerId;
    private String providerName;
    private String category;
    private BigDecimal price;
    private LocalDate availableDate;
    private String status;          // e.g. "AVAILABLE", "BOOKED"
    private String description;

    public OfferDTO() {}

    public Long getId()                                  { return id; }
    public void setId(Long id)                           { this.id = id; }

    public String getProviderId()                        { return providerId; }
    public void setProviderId(String providerId)         { this.providerId = providerId; }

    public String getProviderName()                      { return providerName; }
    public void setProviderName(String providerName)     { this.providerName = providerName; }

    public String getCategory()                          { return category; }
    public void setCategory(String category)             { this.category = category; }

    public BigDecimal getPrice()                         { return price; }
    public void setPrice(BigDecimal price)               { this.price = price; }

    public LocalDate getAvailableDate()                        { return availableDate; }
    public void setAvailableDate(LocalDate availableDate)      { this.availableDate = availableDate; }

    public String getStatus()                            { return status; }
    public void setStatus(String status)                 { this.status = status; }

    public String getDescription()                       { return description; }
    public void setDescription(String description)       { this.description = description; }
}
