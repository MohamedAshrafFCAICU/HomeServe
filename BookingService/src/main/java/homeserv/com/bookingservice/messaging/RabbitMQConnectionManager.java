package homeserv.com.bookingservice.messaging;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.BuiltinExchangeType;
import homeserv.com.bookingservice.config.AppProperties;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.ejb.EJB;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

import java.io.IOException;
import java.util.concurrent.TimeoutException;
import java.util.logging.Level;
import java.util.logging.Logger;


@Singleton
@Startup
@Lock(LockType.READ)
public class RabbitMQConnectionManager {

    private static final Logger log = Logger.getLogger(RabbitMQConnectionManager.class.getName());

    @EJB
    private AppProperties appProperties;

    private Connection connection;
    private Channel channel;

    @PostConstruct
    public void init() {
        try
        {
            ConnectionFactory factory = new ConnectionFactory();
            factory.setHost(appProperties.getRabbitHost());
            factory.setPort(appProperties.getRabbitPort());
            factory.setUsername(appProperties.getRabbitUsername());
            factory.setPassword(appProperties.getRabbitPassword());
            factory.setAutomaticRecoveryEnabled(true);
            factory.setNetworkRecoveryInterval(5000);

            connection = factory.newConnection();
            channel = connection.createChannel();

            declareTopology();

            log.info("RabbitMQ connection established and topology declared.");
        }
        catch (Exception e) {
            log.log(Level.SEVERE, "Failed to initialize RabbitMQ connection", e);
        }
    }

    private void declareTopology() throws IOException {

        String bookingExchange = appProperties.getBookingExchange();
        channel.exchangeDeclare(bookingExchange, BuiltinExchangeType.DIRECT, true);

        String confirmQueue = appProperties.getConfirmationQueue();
        channel.queueDeclare(confirmQueue, true, false, false, null);
        channel.queueBind(confirmQueue, bookingExchange, appProperties.getRoutingConfirmed());

        String rejectQueue = appProperties.getRejectionQueue();
        channel.queueDeclare(rejectQueue, true, false, false, null);
        channel.queueBind(rejectQueue, bookingExchange, appProperties.getRoutingRejected());

        String paymentExchange = appProperties.getPaymentExchange();
        channel.exchangeDeclare(paymentExchange, BuiltinExchangeType.DIRECT, true);

        String paymentFailedQueue = appProperties.getPaymentFailedQueue();
        channel.queueDeclare(paymentFailedQueue, true, false, false, null);
        channel.queueBind(paymentFailedQueue, paymentExchange, appProperties.getRoutingPaymentFailed());

        // Service request match queue
        String matchQueue = "service.request.match.queue";
        channel.queueDeclare(matchQueue, true, false, false, null);
        channel.queueBind(matchQueue, bookingExchange, "service.request.matched");

        log.info("RabbitMQ topology declared: exchanges=[" + bookingExchange + ", " + paymentExchange
                + "], queues=[" + confirmQueue + ", " + rejectQueue + ", " + paymentFailedQueue + ", " + matchQueue + "]");
    }


    public Channel getChannel() {
        return channel;
    }

    public boolean isConnected() {
        return connection != null && connection.isOpen()
                && channel != null && channel.isOpen();
    }

    @PreDestroy
    public void cleanup() {
        try
        {
            if (channel != null && channel.isOpen())
            {
                channel.close();
            }
            if (connection != null && connection.isOpen())
            {
                connection.close();
            }
            log.info("RabbitMQ connection closed cleanly.");
        }
        catch (IOException | TimeoutException e) {
            log.log(Level.WARNING, "Error closing RabbitMQ connection", e);
        }
    }
}
