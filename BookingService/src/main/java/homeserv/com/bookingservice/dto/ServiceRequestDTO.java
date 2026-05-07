package homeserv.com.bookingservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ServiceRequestDTO {

    @NotBlank(message = "category is required")
    private String category;

    @NotNull(message = "maxPrice is required")
    @Positive(message = "maxPrice must be positive")
    private BigDecimal maxPrice;

    @NotNull(message = "requiredDate is required")
    private LocalDate requiredDate;

    public ServiceRequestDTO() {}

    public ServiceRequestDTO(String category, BigDecimal maxPrice, LocalDate requiredDate) {
        this.category     = category;
        this.maxPrice     = maxPrice;
        this.requiredDate = requiredDate;
    }

    public String getCategory()                        { return category; }
    public void setCategory(String category)           { this.category = category; }

    public BigDecimal getMaxPrice()                    { return maxPrice; }
    public void setMaxPrice(BigDecimal maxPrice)       { this.maxPrice = maxPrice; }

    public LocalDate getRequiredDate()                       { return requiredDate; }
    public void setRequiredDate(LocalDate requiredDate)      { this.requiredDate = requiredDate; }
}
