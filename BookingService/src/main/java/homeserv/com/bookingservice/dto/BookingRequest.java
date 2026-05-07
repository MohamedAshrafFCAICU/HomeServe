package homeserv.com.bookingservice.dto;

import jakarta.validation.constraints.NotNull;

public class BookingRequest {

    @NotNull(message = "offerId is required")
    private Long offerId;

    public BookingRequest() {}

    public BookingRequest(Long offerId) {
        this.offerId = offerId;
    }

    public Long getOfferId()             { return offerId; }
    public void setOfferId(Long offerId) { this.offerId = offerId; }
}
