package homeserv.com.offerservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public record OfferUpdateRequest(
        @NotBlank @Size(max = 80) String category,
        @NotNull @DecimalMin(value = "0.01") BigDecimal price,
        @NotNull @FutureOrPresent LocalDate availableDate,
        @Size(max = 1000) String description,
        Boolean available
) {
}
