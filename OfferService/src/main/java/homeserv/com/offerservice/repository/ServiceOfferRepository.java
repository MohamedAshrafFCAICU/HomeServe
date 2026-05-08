package homeserv.com.offerservice.repository;

import homeserv.com.offerservice.domain.OfferStatus;
import homeserv.com.offerservice.domain.ServiceOffer;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ServiceOfferRepository extends JpaRepository<ServiceOffer, Long> {

    List<ServiceOffer> findByStatusOrderByAvailableDateAscPriceAsc(OfferStatus status);

    List<ServiceOffer> findByProviderIdOrderByCreatedAtDesc(String providerId);

    @Query("""
            select o
            from ServiceOffer o
            where lower(o.category) = lower(:category)
              and o.availableDate = :date
              and o.price <= :maxPrice
              and o.status = homeserv.com.offerservice.domain.OfferStatus.AVAILABLE
            order by o.price asc, o.createdAt asc
            """)
    List<ServiceOffer> searchAvailable(
            @Param("category") String category,
            @Param("date") LocalDate date,
            @Param("maxPrice") BigDecimal maxPrice);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update ServiceOffer o
            set o.status = homeserv.com.offerservice.domain.OfferStatus.BOOKED
            where o.id = :id
              and o.status = homeserv.com.offerservice.domain.OfferStatus.AVAILABLE
            """)
    int markBookedIfAvailable(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
            update ServiceOffer o
            set o.status = homeserv.com.offerservice.domain.OfferStatus.AVAILABLE
            where o.id = :id
              and o.status = homeserv.com.offerservice.domain.OfferStatus.BOOKED
            """)
    int releaseIfBooked(@Param("id") Long id);
}
