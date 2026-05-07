package homeserv.com.bookingservice.repositoriesContract;

import homeserv.com.bookingservice.entities.ServiceRequest;
import homeserv.com.bookingservice.entities.ServiceRequestStatus;

import java.util.List;

public interface IServiceRequestRepository {

    ServiceRequest save(ServiceRequest request);

    ServiceRequest findById(Long id);

    List<ServiceRequest> findByCustomerId(String customerId);

    List<ServiceRequest> findAll();

    List<ServiceRequest> findByStatus(ServiceRequestStatus status);

    List<ServiceRequest> findOpenByCategory(String category);

    ServiceRequest update(ServiceRequest request);
}
