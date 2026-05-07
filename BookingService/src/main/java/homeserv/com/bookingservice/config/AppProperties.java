package homeserv.com.bookingservice.config;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.Lock;
import jakarta.ejb.LockType;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import java.util.logging.Logger;

@Singleton
@Startup
@Lock(LockType.READ)
public class AppProperties {

    private static final Logger log = Logger.getLogger(AppProperties.class.getName());

    private Properties appProps      = new Properties();
    private Properties rabbitProps   = new Properties();

    @PostConstruct
    public void init() {
        loadFile("application.properties",      appProps);
        loadFile("rabbitmq.properties", rabbitProps);
        log.info("AppProperties loaded successfully.");
    }

    public String getIdentityServiceUrl()     { return appProps.getProperty("service.identity.url"); }
    public String getOfferServiceUrl()        { return appProps.getProperty("service.offer.url"); }
    public String getWalletServiceUrl()       { return appProps.getProperty("service.wallet.url"); }
    public String getNotificationServiceUrl() { return appProps.getProperty("service.notification.url"); }

    public String getRabbitHost()     { return rabbitProps.getProperty("rabbitmq.host"); }
    public int    getRabbitPort()     { return Integer.parseInt(rabbitProps.getProperty("rabbitmq.port")); }
    public String getRabbitUsername() { return rabbitProps.getProperty("rabbitmq.username"); }
    public String getRabbitPassword() { return rabbitProps.getProperty("rabbitmq.password"); }

    public String getBookingExchange()        { return rabbitProps.getProperty("rabbitmq.exchange.booking"); }
    public String getPaymentExchange()        { return rabbitProps.getProperty("rabbitmq.exchange.payment"); }

    public String getConfirmationQueue()      { return rabbitProps.getProperty("rabbitmq.queue.booking.confirmation"); }
    public String getRejectionQueue()         { return rabbitProps.getProperty("rabbitmq.queue.booking.rejection"); }
    public String getPaymentFailedQueue()     { return rabbitProps.getProperty("rabbitmq.queue.payment.failed"); }

    public String getRoutingConfirmed()       { return rabbitProps.getProperty("rabbitmq.routing.booking.confirmed"); }
    public String getRoutingRejected()        { return rabbitProps.getProperty("rabbitmq.routing.booking.rejected"); }
    public String getRoutingPaymentFailed()   { return rabbitProps.getProperty("rabbitmq.routing.payment.failed"); }

    private void loadFile(String fileName, Properties target) {
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (is == null) throw new RuntimeException("File not found: " + fileName);
            target.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load: " + fileName, e);
        }
    }
}