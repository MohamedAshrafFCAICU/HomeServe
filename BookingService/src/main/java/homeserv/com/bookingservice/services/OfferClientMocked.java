package homeserv.com.bookingservice.services;

import homeserv.com.bookingservice.dto.OfferDTO;
import homeserv.com.bookingservice.servicesContract.IOfferClient;
import jakarta.ejb.Stateless;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Stateless
public class OfferClientMocked implements IOfferClient
{
    @Override
    public OfferDTO getOfferById(Long offerId) {
        OfferDTO offerDTO = new OfferDTO();
        offerDTO.setId(offerId);
        offerDTO.setStatus("AVAILABLE");
        offerDTO.setCategory("Ay 7aga");
        offerDTO.setPrice(BigDecimal.valueOf(700));
        offerDTO.setProviderId("4901ae11-44ed-48d2-89bc-169a86959c9e");
        offerDTO.setProviderName("ProviderName");
        offerDTO.setDescription("Description");
        offerDTO.setAvailableDate(LocalDate.now());
        return offerDTO;
    }

    @Override
    public List<OfferDTO> findMatchingOffers(String category, LocalDate date, BigDecimal maxPrice) {

        List<OfferDTO> offers = new ArrayList<>();
        OfferDTO offerDTO = new OfferDTO();
        offerDTO.setId(1L);
        offerDTO.setStatus("AVAILABLE");
        offerDTO.setCategory(category);
        offerDTO.setPrice(maxPrice);
        offerDTO.setProviderId("4901ae11-44ed-48d2-89bc-169a86959c9e");
        offerDTO.setProviderName("ProviderName");
        offerDTO.setDescription("Description");
        offerDTO.setAvailableDate(date);

        offers.add(offerDTO);
        return offers;

    }

    @Override
    public boolean markOfferBooked(Long offerId) {
        return true;
    }

    @Override
    public boolean releaseOffer(Long offerId) {
        return true;
    }
}
