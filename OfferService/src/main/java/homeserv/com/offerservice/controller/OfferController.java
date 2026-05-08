package homeserv.com.offerservice.controller;

import homeserv.com.offerservice.dto.OfferRequest;
import homeserv.com.offerservice.dto.OfferResponse;
import homeserv.com.offerservice.dto.OfferUpdateRequest;
import homeserv.com.offerservice.exception.BadRequestException;
import homeserv.com.offerservice.security.CurrentUser;
import homeserv.com.offerservice.security.CurrentUserService;
import homeserv.com.offerservice.service.OfferManagementService;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/offers", "/api/offers"})
public class OfferController {

    private final OfferManagementService offerService;
    private final CurrentUserService currentUserService;

    public OfferController(OfferManagementService offerService, CurrentUserService currentUserService) {
        this.offerService = offerService;
        this.currentUserService = currentUserService;
    }

    @GetMapping("/{offerId}")
    public OfferResponse getById(@PathVariable Long offerId) {
        return offerService.getById(offerId);
    }

    @GetMapping("/search")
    public List<OfferResponse> search(
            @RequestParam String category,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam BigDecimal maxPrice) {
        if (category == null || category.isBlank()) {
            throw new BadRequestException("category is required");
        }
        if (maxPrice.signum() <= 0) {
            throw new BadRequestException("maxPrice must be greater than zero");
        }
        return offerService.search(category, date, maxPrice);
    }

    @GetMapping("/active")
    public List<OfferResponse> getActiveOffers() {
        return offerService.getActiveOffers();
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('ServiceProvider')")
    public List<OfferResponse> getMyOffers() {
        CurrentUser provider = currentUserService.requireUser();
        return offerService.getProviderOffers(provider.userId());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ServiceProvider')")
    public OfferResponse create(@Valid @RequestBody OfferRequest request) {
        CurrentUser provider = currentUserService.requireUser();
        return offerService.create(provider, request);
    }

    @PutMapping("/{offerId}")
    @PreAuthorize("hasRole('ServiceProvider')")
    public OfferResponse update(@PathVariable Long offerId, @Valid @RequestBody OfferUpdateRequest request) {
        CurrentUser provider = currentUserService.requireUser();
        return offerService.update(offerId, provider, request);
    }

    @PutMapping("/{offerId}/book")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void book(@PathVariable Long offerId) {
        offerService.book(offerId);
    }

    @PutMapping("/{offerId}/release")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void release(@PathVariable Long offerId) {
        offerService.release(offerId);
    }
}
