package homeserv.com.offerservice.service;

import homeserv.com.offerservice.config.CacheConfig;
import homeserv.com.offerservice.domain.Category;
import homeserv.com.offerservice.domain.OfferStatus;
import homeserv.com.offerservice.domain.ServiceOffer;
import homeserv.com.offerservice.dto.OfferRequest;
import homeserv.com.offerservice.dto.OfferResponse;
import homeserv.com.offerservice.dto.OfferUpdateRequest;
import homeserv.com.offerservice.exception.ConflictException;
import homeserv.com.offerservice.exception.ForbiddenException;
import homeserv.com.offerservice.exception.NotFoundException;
import homeserv.com.offerservice.repository.ServiceOfferRepository;
import homeserv.com.offerservice.security.CurrentUser;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OfferManagementService {

    private final ServiceOfferRepository offerRepository;
    private final CategoryService categoryService;

    public OfferManagementService(ServiceOfferRepository offerRepository, CategoryService categoryService) {
        this.offerRepository = offerRepository;
        this.categoryService = categoryService;
    }

    public OfferResponse getById(Long id) {
        return OfferResponse.from(requireOffer(id));
    }

    @Cacheable(
            value = CacheConfig.OFFER_SEARCH_CACHE,
            key = "#category.toLowerCase() + '|' + #date.toString() + '|' + #maxPrice.toPlainString()")
    public List<OfferResponse> search(String category, LocalDate date, BigDecimal maxPrice) {
        return offerRepository.searchAvailable(category.trim(), date, maxPrice)
                .stream()
                .map(OfferResponse::from)
                .toList();
    }

    public List<OfferResponse> getActiveOffers() {
        return offerRepository.findByStatusOrderByAvailableDateAscPriceAsc(OfferStatus.AVAILABLE)
                .stream()
                .map(OfferResponse::from)
                .toList();
    }

    public List<OfferResponse> getProviderOffers(String providerId) {
        return offerRepository.findByProviderIdOrderByCreatedAtDesc(providerId)
                .stream()
                .map(OfferResponse::from)
                .toList();
    }

    @Transactional
    @CacheEvict(value = CacheConfig.OFFER_SEARCH_CACHE, allEntries = true)
    public OfferResponse create(CurrentUser provider, OfferRequest request) {
        Category category = categoryService.requireActiveCategory(request.category());

        ServiceOffer offer = new ServiceOffer();
        offer.setProviderId(provider.userId());
        offer.setProviderName(provider.displayName());
        offer.setCategory(category.getName());
        offer.setPrice(request.price());
        offer.setAvailableDate(request.availableDate());
        offer.setDescription(trimToNull(request.description()));
        offer.setStatus(OfferStatus.AVAILABLE);

        return OfferResponse.from(offerRepository.save(offer));
    }

    @Transactional
    @CacheEvict(value = CacheConfig.OFFER_SEARCH_CACHE, allEntries = true)
    public OfferResponse update(Long id, CurrentUser provider, OfferUpdateRequest request) {
        ServiceOffer offer = requireOffer(id);
        if (!offer.getProviderId().equals(provider.userId())) {
            throw new ForbiddenException("You can only update your own offers");
        }
        if (offer.getStatus() == OfferStatus.BOOKED) {
            throw new ConflictException("Booked offers cannot be updated");
        }

        Category category = categoryService.requireActiveCategory(request.category());
        offer.setCategory(category.getName());
        offer.setPrice(request.price());
        offer.setAvailableDate(request.availableDate());
        offer.setDescription(trimToNull(request.description()));
        if (request.available() != null) {
            offer.setStatus(request.available() ? OfferStatus.AVAILABLE : OfferStatus.UNAVAILABLE);
        }

        return OfferResponse.from(offerRepository.save(offer));
    }

    @Transactional
    @CacheEvict(value = CacheConfig.OFFER_SEARCH_CACHE, allEntries = true)
    public void book(Long id) {
        ensureOfferExists(id);
        int updated = offerRepository.markBookedIfAvailable(id);
        if (updated == 0) {
            throw new ConflictException("Offer is no longer available");
        }
    }

    @Transactional
    @CacheEvict(value = CacheConfig.OFFER_SEARCH_CACHE, allEntries = true)
    public void release(Long id) {
        ServiceOffer offer = requireOffer(id);
        if (offer.getStatus() == OfferStatus.AVAILABLE) {
            return;
        }
        if (offer.getStatus() == OfferStatus.UNAVAILABLE) {
            throw new ConflictException("Unavailable offer cannot be released");
        }

        int updated = offerRepository.releaseIfBooked(id);
        if (updated == 0) {
            throw new ConflictException("Offer could not be released");
        }
    }

    private ServiceOffer requireOffer(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Offer not found with id: " + id));
    }

    private void ensureOfferExists(Long id) {
        if (!offerRepository.existsById(id)) {
            throw new NotFoundException("Offer not found with id: " + id);
        }
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isBlank()) {
            return null;
        }
        return value.trim();
    }
}
