package homeserv.com.notificationservice.messaging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // ─── Exchanges ────────────────────────────────────────

    @Bean
    public DirectExchange bookingExchange() {
        return new DirectExchange("booking.exchange", true, false);
    }

    @Bean
    public DirectExchange paymentsExchange() {
        return new DirectExchange("payments.exchange", true, false);
    }

    // ─── Queues ───────────────────────────────────────────

    @Bean
    public Queue bookingConfirmationQueue() {
        return QueueBuilder.durable("booking.confirmation.queue").build();
    }

    @Bean
    public Queue bookingRejectionQueue() {
        return QueueBuilder.durable("booking.rejection.queue").build();
    }

    @Bean
    public Queue paymentFailedQueue() {
        return QueueBuilder.durable("payment.failed.queue").build();
    }

    @Bean
    public Queue serviceRequestMatchQueue() {
        return QueueBuilder.durable("service.request.match.queue").build();
    }

    // ─── Bindings ─────────────────────────────────────────

    @Bean
    public Binding bookingConfirmationBinding() {
        return BindingBuilder.bind(bookingConfirmationQueue())
                .to(bookingExchange())
                .with("booking.confirmed");
    }

    @Bean
    public Binding bookingRejectionBinding() {
        return BindingBuilder.bind(bookingRejectionQueue())
                .to(bookingExchange())
                .with("booking.rejected");
    }

    @Bean
    public Binding paymentFailedBinding() {
        return BindingBuilder.bind(paymentFailedQueue())
                .to(paymentsExchange())
                .with("PaymentFailed");
    }

    @Bean
    public Binding serviceRequestMatchBinding() {
        return BindingBuilder.bind(serviceRequestMatchQueue())
                .to(bookingExchange())
                .with("service.request.matched");
    }

    // ─── Message Converter ────────────────────────────────

    @Bean
    public MessageConverter jsonMessageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(mapper);
    }
}
