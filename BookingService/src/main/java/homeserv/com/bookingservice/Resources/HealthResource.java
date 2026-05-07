package homeserv.com.bookingservice.Resources;

import homeserv.com.bookingservice.messaging.RabbitMQConnectionManager;

import jakarta.ejb.EJB;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.util.Map;

@Path("/health")
@Produces(MediaType.APPLICATION_JSON)
public class HealthResource {

    @EJB
    private RabbitMQConnectionManager rabbitMQConnectionManager;

    @GET
    public Response healthCheck() {
        boolean rabbitConnected = rabbitMQConnectionManager != null
                && rabbitMQConnectionManager.isConnected();

        return Response.ok(Map.of(
                "service", "BookingService",
                "status", "UP",
                "rabbitMQ", rabbitConnected ? "CONNECTED" : "DISCONNECTED",
                "timestamp", LocalDateTime.now().toString()
        )).build();
    }
}
