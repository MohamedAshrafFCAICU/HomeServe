package homeserv.com.bookingservice.repositories;

import homeserv.com.bookingservice.entities.Booking;
import homeserv.com.bookingservice.entities.BookingStatus;
import homeserv.com.bookingservice.repositoriesContract.IBookingRepository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.logging.Logger;

@Stateless
public class BookingRepository implements IBookingRepository {

    private static final Logger log = Logger.getLogger(BookingRepository.class.getName());

    @PersistenceContext(unitName = "BookingPU")
    private EntityManager em;

    @Override
    public Booking save(Booking booking) {
        em.persist(booking);
        em.flush();
        log.info("Persisted Booking id=" + booking.getId());
        return booking;
    }

    @Override
    public Booking findById(Long id) {
        return em.find(Booking.class, id);
    }

    @Override
    public List<Booking> findByCustomerId(String customerId) {
        return em.createQuery(
                        "SELECT b FROM Booking b WHERE b.customerId = :cid ORDER BY b.createdAt DESC",
                        Booking.class)
                .setParameter("cid", customerId)
                .getResultList();
    }

    @Override
    public List<Booking> findByProviderId(String providerId) {
        return em.createQuery(
                        "SELECT b FROM Booking b WHERE b.providerId = :pid ORDER BY b.createdAt DESC",
                        Booking.class)
                .setParameter("pid", providerId)
                .getResultList();
    }

    @Override
    public List<Booking> findByProviderIdAndStatus(String providerId, BookingStatus status) {
        return em.createQuery(
                        "SELECT b FROM Booking b WHERE b.providerId = :pid AND b.status = :st ORDER BY b.createdAt DESC",
                        Booking.class)
                .setParameter("pid", providerId)
                .setParameter("st", status)
                .getResultList();
    }

    @Override
    public List<Booking> findAll() {
        return em.createQuery(
                        "SELECT b FROM Booking b ORDER BY b.createdAt DESC",
                        Booking.class)
                .getResultList();
    }

    @Override
    public Booking update(Booking booking) {
        Booking merged = em.merge(booking);
        em.flush();
        return merged;
    }

    @Override
    public void delete(Long id) {
        if (id == null) {
            log.warning("delete() called with null id — skipping");
            return;
        }

        Booking booking = em.find(Booking.class, id);

        if (booking == null) {
            log.warning("Booking not found for delete, already removed? id=" + id);
            return; // idempotent — not an error
        }

        em.remove(booking);
        em.flush();
        log.info("Booking deleted id=" + id);
    }
}
