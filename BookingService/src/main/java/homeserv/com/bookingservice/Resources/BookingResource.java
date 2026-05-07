package homeserv.com.bookingservice.Resources;

import homeserv.com.bookingservice.dto.BookingRequest;
import homeserv.com.bookingservice.dto.BookingResponse;
import homeserv.com.bookingservice.exceptions.ClientException;
import homeserv.com.bookingservice.exceptions.ForbiddenException;
import homeserv.com.bookingservice.exceptions.UnAuthorizedException;
import homeserv.com.bookingservice.security.SecurityContext;
import homeserv.com.bookingservice.security.SecurityContextHolder;
import homeserv.com.bookingservice.servicesContract.IBookingService;

import jakarta.ejb.EJB;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookingResource {

    private static final Logger log = Logger.getLogger(BookingResource.class.getName());

    @EJB
    private IBookingService bookingService;

    @Inject
    private SecurityContextHolder securityContextHolder;

    @POST
    public Response createBooking(BookingRequest bookingRequest)
    {
        SecurityContext security = getSecurity();

        if (!security.isCustomer())
            throw new ForbiddenException("Only customers can create bookings");

        if (bookingRequest == null || bookingRequest.getOfferId() == null)
            throw new ClientException("offerId is required in the request body");

        BookingResponse response = bookingService.createBooking(security, bookingRequest);

        return Response.status(Response.Status.CREATED)
                .entity(Map.of(
                        "success", true,
                        "message", "Booking created successfully",
                        "data", response
                ))
                .build();
    }

    /**
     * GET /api/bookings/{id}
     */
    @GET
    @Path("/{id}")
    public Response getBookingById(@PathParam("id") Long id)
    {
        getSecurity();

        BookingResponse response = bookingService.getBookingById(id);

        return Response.ok(Map.of(
                "success", true,
                "data", response
        )).build();
    }

    /**
     * GET /api/bookings/my
     */
    @GET
    @Path("/my")
    public Response getMyBookings()
    {
        SecurityContext security = getSecurity();

        List<BookingResponse> bookings;

        if (security.isCustomer())
        {
            bookings = bookingService.getCustomerBookings(security.getUserId());
        }
        else if (security.isServiceProvider())
        {
            bookings = bookingService.getProviderBookings(security.getUserId());
        }
        else
        {
            throw new ForbiddenException("Access denied for this role");
        }

        return Response.ok(Map.of(
                "success", true,
                "count", bookings.size(),
                "data", bookings
        )).build();
    }

    /**
     * GET /api/bookings/provider/completed
     */
    @GET
    @Path("/provider/completed")
    public Response getProviderCompletedBookings()
    {
        SecurityContext security = getSecurity();

        if (!security.isServiceProvider())
        {
            throw new ForbiddenException("Only service providers can access this endpoint");
        }

        List<BookingResponse> bookings =
                bookingService.getProviderCompletedBookings(security.getUserId());

        return Response.ok(Map.of(
                "success", true,
                "count", bookings.size(),
                "data", bookings
        )).build();
    }

    /**
     * GET /api/bookings/provider/pending
     */
    @GET
    @Path("/provider/pending")
    public Response getProviderPendingBookings()
    {
        SecurityContext security = getSecurity();

        if (!security.isServiceProvider())
        {
            throw new ForbiddenException("Only service providers can access this endpoint");
        }

        List<BookingResponse> bookings = bookingService.getProviderPendingBookings(security.getUserId());

        return Response.ok(Map.of(
                "success", true,
                "count", bookings.size(),
                "data", bookings
        )).build();
    }

    /**
     * GET /api/bookings/all
     */
    @GET
    @Path("/all")
    public Response getAllBookings()
    {
        SecurityContext security = getSecurity();

        if (!security.isAdmin())
        {
            throw new ForbiddenException("Only admins can view all bookings");
        }

        List<BookingResponse> bookings = bookingService.getAllBookings();

        return Response.ok(Map.of(
                "success", true,
                "count", bookings.size(),
                "data", bookings
        )).build();
    }

    /**
     * PUT /api/bookings/{id}/complete
     */
    @PUT
    @Path("/{id}/complete")
    public Response completeBooking(@PathParam("id") Long id)
    {
        SecurityContext security = getSecurity();

        if (!security.isServiceProvider())
            throw new ForbiddenException("Only service providers can complete bookings");

        BookingResponse response = bookingService.completeBooking(security, id);

        return Response.ok(Map.of(
                "success", true,
                "message", "Booking marked as completed",
                "data", response
        )).build();
    }

    private SecurityContext getSecurity()
    {
        SecurityContext security = securityContextHolder.getSecurityContext();

        if (security == null || !security.isAuthenticated())
        {
            throw new UnAuthorizedException(
                    "Authentication required");
        }

        return security;
    }
}