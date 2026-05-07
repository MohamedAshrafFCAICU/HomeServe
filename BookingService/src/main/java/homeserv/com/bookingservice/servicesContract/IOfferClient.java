package homeserv.com.bookingservice.servicesContract;

import homeserv.com.bookingservice.dto.OfferDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface IOfferClient
{
    public OfferDTO getOfferById(Long offerId);

    public List<OfferDTO> findMatchingOffers(String category, LocalDate date, BigDecimal maxPrice);

    public boolean markOfferBooked(Long offerId);

    public boolean releaseOffer(Long offerId);
}
