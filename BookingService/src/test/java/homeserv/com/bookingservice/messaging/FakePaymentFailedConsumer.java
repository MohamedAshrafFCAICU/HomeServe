package homeserv.com.bookingservice.messaging;

import com.rabbitmq.client.*;

import java.nio.charset.StandardCharsets;

public class FakePaymentFailedConsumer {

    private static final String QUEUE_NAME  = "payment.failed.queue";
    private static final String EXCHANGE    = "payments.exchange";
    private static final String ROUTING_KEY = "PaymentFailed";

    public static void main(String[] args) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        factory.setPort(5672);
        factory.setUsername("guest");
        factory.setPassword("guest");

        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();

        // Ensure exchange and queue exist
        channel.exchangeDeclare(EXCHANGE, BuiltinExchangeType.DIRECT, true);
        channel.queueDeclare(QUEUE_NAME, true, false, false, null);
        channel.queueBind(QUEUE_NAME, EXCHANGE, ROUTING_KEY);

        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║   FAKE PAYMENT FAILED CONSUMER (ADMIN)                ║");
        System.out.println("║  Listening on queue: " + QUEUE_NAME + "           ║");
        System.out.println("║  Exchange: " + EXCHANGE + " (direct)              ║");
        System.out.println("║  Routing Key: " + ROUTING_KEY + "                        ║");
        System.out.println("║  Waiting for payment failure events...                   ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
            String routingKey = delivery.getEnvelope().getRoutingKey();

            System.out.println();
            System.out.println("┌───  PAYMENT FAILED (ADMIN ALERT) ──────────────────");
            System.out.println("│ Routing Key: " + routingKey);
            System.out.println("│ Exchange:    " + delivery.getEnvelope().getExchange());
            System.out.println("│ Timestamp:   " + java.time.LocalDateTime.now());
            System.out.println("│ Message:     " + message);
            System.out.println("└────────────────────────────────────────────────────────");
            System.out.println();

            // Simulate admin notification
            System.out.println("  → [ADMIN] Payment failure recorded. Would trigger admin dashboard alert.");

            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
        };

        channel.basicConsume(QUEUE_NAME, false, deliverCallback, consumerTag -> {
            System.out.println("Consumer cancelled: " + consumerTag);
        });

        System.out.println("Press Ctrl+C to stop...");
        Thread.currentThread().join();
    }
}
