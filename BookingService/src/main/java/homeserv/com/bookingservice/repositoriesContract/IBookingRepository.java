package homeserv.com.bookingservice.repositoriesContract;

import homeserv.com.bookingservice.entities.Booking;
import homeserv.com.bookingservice.entities.BookingStatus;

import java.util.List;

public interface IBookingRepository {

    Booking save(Booking booking);

    Booking findById(Long id);

    List<Booking> findByCustomerId(String customerId);

    List<Booking> findByProviderId(String providerId);

    List<Booking> findByProviderIdAndStatus(String providerId, BookingStatus status);

    List<Booking> findAll();

    Booking update(Booking booking);

    public void delete(Long id);
}
