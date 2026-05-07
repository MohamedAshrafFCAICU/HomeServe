package homeserv.com.bookingservice.servicesContract;

import homeserv.com.bookingservice.dto.BookingResponse;
import homeserv.com.bookingservice.dto.ServiceRequestDTO;
import homeserv.com.bookingservice.dto.ServiceRequestResponse;
import homeserv.com.bookingservice.security.SecurityContext;

import java.util.List;

public interface IServiceRequestService {

    ServiceRequestResponse createServiceRequest(SecurityContext securityContext, ServiceRequestDTO dto);

    ServiceRequestResponse getServiceRequestById(Long id);

    List<ServiceRequestResponse> getCustomerServiceRequests(String customerId);

    List<ServiceRequestResponse> getMatchingRequests(String category);

    BookingResponse acceptServiceRequest(SecurityContext securityContext, Long requestId);

    List<ServiceRequestResponse> getAllServiceRequests();
}
