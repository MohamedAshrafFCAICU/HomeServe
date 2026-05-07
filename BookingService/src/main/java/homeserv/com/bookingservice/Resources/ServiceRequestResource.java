package homeserv.com.bookingservice.Resources;

import homeserv.com.bookingservice.dto.BookingResponse;
import homeserv.com.bookingservice.dto.ServiceRequestDTO;
import homeserv.com.bookingservice.dto.ServiceRequestResponse;
import homeserv.com.bookingservice.exceptions.ClientException;
import homeserv.com.bookingservice.exceptions.ForbiddenException;
import homeserv.com.bookingservice.exceptions.UnAuthorizedException;
import homeserv.com.bookingservice.security.SecurityContext;
import homeserv.com.bookingservice.security.SecurityContextHolder;
import homeserv.com.bookingservice.servicesContract.IServiceRequestService;

import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Path("/bookings/requests")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ServiceRequestResource {

    private static final Logger log = Logger.getLogger(ServiceRequestResource.class.getName());

    @EJB
    private IServiceRequestService serviceRequestService;

    @Inject
    private SecurityContextHolder securityContextHolder;

    /**
     * POST /api/bookings/requests
     */
    @POST
    public Response createServiceRequest(ServiceRequestDTO dto)
    {
        SecurityContext security = getSecurity();

        if (!security.isCustomer())
        {
            throw new ForbiddenException("Only customers can create service requests");
        }

        if (dto == null || dto.getCategory() == null || dto.getMaxPrice() == null || dto.getRequiredDate() == null)
        {
            throw new ClientException("category, maxPrice, and requiredDate are required");
        }

        ServiceRequestResponse response = serviceRequestService.createServiceRequest(security, dto);

        return Response.status(Response.Status.CREATED)
                .entity(Map.of(
                        "success", true,
                        "message",
                        response.getStatus().name().equals("MATCHED")
                                ? "Service request created and matched with a provider!"
                                : "Service request created. Waiting for matching offers.",
                        "data", response
                ))
                .build();
    }

    /**
     * GET /api/bookings/requests/{id}
     */
    @GET
    @Path("/{id}")
    public Response getServiceRequestById(@PathParam("id") Long id)
    {
        getSecurity();

        ServiceRequestResponse response = serviceRequestService.getServiceRequestById(id);

        return Response.ok(Map.of(
                "success", true,
                "data", response
        )).build();
    }

    /**
     * GET /api/bookings/requests/my
     */
    @GET
    @Path("/my")
    public Response getMyServiceRequests()
    {
        SecurityContext security = getSecurity();

        if (!security.isCustomer())
        {
            throw new ForbiddenException("Only customers can view their service requests");
        }

        List<ServiceRequestResponse> requests = serviceRequestService.getCustomerServiceRequests(security.getUserId());

        return Response.ok(Map.of(
                "success", true,
                "count", requests.size(),
                "data", requests
        )).build();
    }

    /**
     * GET /api/bookings/requests/matching
     */
    @GET
    @Path("/matching")
    public Response getMatchingRequests()
    {
        SecurityContext security = getSecurity();

        if (!security.isServiceProvider())
        {
            throw new ForbiddenException("Only service providers can view matching requests");
        }

        String profession = security.getProfessionType();

        if (profession == null || profession.isBlank())
        {
            throw new ClientException("Your profession type is not set. Cannot find matching requests.");
        }

        List<ServiceRequestResponse> requests = serviceRequestService.getMatchingRequests(profession);

        return Response.ok(Map.of(
                "success", true,
                "count", requests.size(),
                "data", requests
        )).build();
    }

    /**
     * POST /api/bookings/requests/{id}/accept
     */
    @POST
    @Path("/{id}/accept")
    public Response acceptServiceRequest(@PathParam("id") Long requestId)
    {
        SecurityContext security = getSecurity();

        if (!security.isServiceProvider())
        {
            throw new ForbiddenException("Only service providers can accept service requests");
        }

        BookingResponse booking = serviceRequestService.acceptServiceRequest(security, requestId);

        return Response.ok(Map.of(
                "success", true,
                "message", "Service request accepted! Booking created.",
                "data", booking
        )).build();
    }

    /**
     * GET /api/bookings/requests/all
     */
    @GET
    @Path("/all")
    public Response getAllServiceRequests()
    {
        SecurityContext security = getSecurity();

        if (!security.isAdmin())
        {
            throw new ForbiddenException("Only admins can view all service requests");
        }

        List<ServiceRequestResponse> requests = serviceRequestService.getAllServiceRequests();

        return Response.ok(Map.of(
                "success", true,
                "count", requests.size(),
                "data", requests
        )).build();
    }

    private SecurityContext getSecurity()
    {
        SecurityContext security = securityContextHolder.getSecurityContext();

        if (security == null || !security.isAuthenticated())
        {
            throw new UnAuthorizedException("Authentication required");
        }

        return security;
    }
}