package homeserv.com.bookingservice.repositories;

import homeserv.com.bookingservice.entities.ServiceRequest;
import homeserv.com.bookingservice.entities.ServiceRequestStatus;
import homeserv.com.bookingservice.repositoriesContract.IServiceRequestRepository;

import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

import java.util.List;
import java.util.logging.Logger;

@Stateless
public class ServiceRequestRepository implements IServiceRequestRepository {

    private static final Logger log = Logger.getLogger(ServiceRequestRepository.class.getName());

    @PersistenceContext(unitName = "BookingPU")
    private EntityManager em;

    @Override
    public ServiceRequest save(ServiceRequest request) {
        em.persist(request);
        em.flush();
        log.info("Persisted ServiceRequest id=" + request.getId());
        return request;
    }

    @Override
    public ServiceRequest findById(Long id) {
        return em.find(ServiceRequest.class, id);
    }

    @Override
    public List<ServiceRequest> findByCustomerId(String customerId) {
        return em.createQuery(
                        "SELECT sr FROM ServiceRequest sr WHERE sr.customerId = :cid ORDER BY sr.createdAt DESC",
                        ServiceRequest.class)
                .setParameter("cid", customerId)
                .getResultList();
    }

    @Override
    public List<ServiceRequest> findAll() {
        return em.createQuery(
                        "SELECT sr FROM ServiceRequest sr ORDER BY sr.createdAt DESC",
                        ServiceRequest.class)
                .getResultList();
    }

    @Override
    public List<ServiceRequest> findByStatus(ServiceRequestStatus status) {
        return em.createQuery(
                        "SELECT sr FROM ServiceRequest sr WHERE sr.status = :st ORDER BY sr.createdAt DESC",
                        ServiceRequest.class)
                .setParameter("st", status)
                .getResultList();
    }

    @Override
    public List<ServiceRequest> findOpenByCategory(String category) {
        return em.createQuery(
                        "SELECT sr FROM ServiceRequest sr WHERE sr.status = :st AND LOWER(sr.category) = LOWER(:cat) ORDER BY sr.createdAt DESC",
                        ServiceRequest.class)
                .setParameter("st", ServiceRequestStatus.OPEN)
                .setParameter("cat", category)
                .getResultList();
    }

    @Override
    public ServiceRequest update(ServiceRequest request) {
        ServiceRequest merged = em.merge(request);
        em.flush();
        return merged;
    }
}
