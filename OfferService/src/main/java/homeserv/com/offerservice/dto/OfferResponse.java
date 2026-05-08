package homeserv.com.offerservice.dto;

import homeserv.com.offerservice.domain.ServiceOffer;
import java.math.BigDecimal;
import java.time.LocalDate;

public record OfferResponse(
        Long id,
        String providerId,
        String providerName,
        String category,
        BigDecimal price,
        LocalDate availableDate,
        String status,
        String description
) {
    public static OfferResponse from(ServiceOffer offer) {
        return new OfferResponse(
                offer.getId(),
                offer.getProviderId(),
                offer.getProviderName(),
                offer.getCategory(),
                offer.getPrice(),
                offer.getAvailableDate(),
                offer.getStatus().name(),
                offer.getDescription());
    }
}
