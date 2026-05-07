package homeserv.com.bookingservice.servicesContract;

import homeserv.com.bookingservice.dto.BookingRequest;
import homeserv.com.bookingservice.dto.BookingResponse;
import homeserv.com.bookingservice.security.SecurityContext;

import java.util.List;

public interface IBookingService {


    BookingResponse createBooking(SecurityContext securityContext, BookingRequest request);

    BookingResponse getBookingById(Long id);

    List<BookingResponse> getCustomerBookings(String customerId);

    List<BookingResponse> getProviderBookings(String providerId);

    List<BookingResponse> getProviderCompletedBookings(String providerId);

    List<BookingResponse> getProviderPendingBookings(String providerId);

    List<BookingResponse> getAllBookings();

    BookingResponse completeBooking(SecurityContext securityContext, Long bookingId);
}
