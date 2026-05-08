package homeserv.com.bookingservice.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.AMQP;
import homeserv.com.bookingservice.config.AppProperties;
import homeserv.com.bookingservice.dto.BookingEventMessage;
import homeserv.com.bookingservice.services.IdentityClient;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;


@Stateless
public class BookingEventProducer
{

    private static final Logger log = Logger.getLogger(BookingEventProducer.class.getName());

    @EJB
    private RabbitMQConnectionManager connectionManager;

    @EJB
    private AppProperties appProperties;

    @EJB
    private IdentityClient identityClient;

    private final ObjectMapper mapper = new ObjectMapper().registerModule(new JavaTimeModule());


    public void publishBookingConfirmed(BookingEventMessage message)
    {
        message.setEventType(appProperties.getRoutingConfirmed());
        message.setStatus("CONFIRMED");
        publish(appProperties.getBookingExchange(), appProperties.getRoutingConfirmed(), message);
    }


    public void publishBookingRejected(BookingEventMessage message)
    {
        message.setEventType(appProperties.getRoutingRejected());
        message.setStatus("REJECTED");
        publish(appProperties.getBookingExchange(), appProperties.getRoutingRejected(), message);
    }


    public void publishPaymentFailed(BookingEventMessage message)
    {
        message.setEventType(appProperties.getRoutingPaymentFailed());
        message.setStatus("PAYMENT_FAILED");

        List<String> adminIds = identityClient.getAllAdminIds();

        if (adminIds.isEmpty())
        {
            log.warning("No admin IDs found from Identity Service. Publishing payment-failed event without recipientId.");
            publish(appProperties.getPaymentExchange(), appProperties.getRoutingPaymentFailed(), message);
            return;
        }

        for (String adminId : adminIds)
        {
            message.setRecipientId(adminId);
            publish(appProperties.getPaymentExchange(), appProperties.getRoutingPaymentFailed(), message);
            log.info("Published payment-failed event for admin: " + adminId);
        }
    }

    public void publishServiceRequestMatched(BookingEventMessage message)
    {
        message.setEventType("service.request.matched");
        message.setStatus("MATCHED");
        publish(appProperties.getBookingExchange(), "service.request.matched", message);
    }

    private void publish(String exchange, String routingKey, BookingEventMessage message) {
        try
        {
            Channel channel = connectionManager.getChannel();
            if (channel == null || !channel.isOpen())
            {
                log.severe("RabbitMQ channel is not available. Cannot publish event.");
                return;
            }

            String json = mapper.writeValueAsString(message);
            byte[] body = json.getBytes(StandardCharsets.UTF_8);

            AMQP.BasicProperties props = new AMQP.BasicProperties.Builder()
                    .contentType("application/json")
                    .deliveryMode(2)
                    .build();

            channel.basicPublish(exchange, routingKey, props, body);

            log.info("Published event to exchange='" + exchange
                    + "' routingKey='" + routingKey
                    + "' → " + message);
        }
        catch (Exception e)
        {
            log.log(Level.SEVERE, "Failed to publish event to exchange=" + exchange + " routingKey=" + routingKey, e);
        }
    }
}
