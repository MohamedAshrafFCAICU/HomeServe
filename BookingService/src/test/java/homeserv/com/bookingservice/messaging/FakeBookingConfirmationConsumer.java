package homeserv.com.bookingservice.messaging;

import com.rabbitmq.client.*;

import java.nio.charset.StandardCharsets;


public class FakeBookingConfirmationConsumer {

    private static final String QUEUE_NAME = "booking.confirmation.queue";
    private static final String EXCHANGE   = "booking.exchange";
    private static final String ROUTING_KEY = "booking.confirmed";

    public static void main(String[] args) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        factory.setPort(5672);
        factory.setUsername("admin");
        factory.setPassword("admin");

        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();

        // Ensure exchange and queue exist
        channel.exchangeDeclare(EXCHANGE, BuiltinExchangeType.DIRECT, true);
        channel.queueDeclare(QUEUE_NAME, true, false, false, null);
        channel.queueBind(QUEUE_NAME, EXCHANGE, ROUTING_KEY);

        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║  FAKE BOOKING CONFIRMATION CONSUMER                  ║");
        System.out.println("║  Listening on queue: " + QUEUE_NAME + "       ║");
        System.out.println("║  Waiting for confirmed booking messages...               ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
            String routingKey = delivery.getEnvelope().getRoutingKey();

            System.out.println();
            System.out.println("┌───  BOOKING CONFIRMED ───────────────────────────────");
            System.out.println("│ Routing Key: " + routingKey);
            System.out.println("│ Timestamp:   " + java.time.LocalDateTime.now());
            System.out.println("│ Message:     " + message);
            System.out.println("└────────────────────────────────────────────────────────");
            System.out.println();

            // Simulate NotificationService processing
            System.out.println("  → [NotificationService] Would send email/push to customer + provider");

            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
        };

        channel.basicConsume(QUEUE_NAME, false, deliverCallback, consumerTag -> {
            System.out.println("Consumer cancelled: " + consumerTag);
        });

        System.out.println("Press Ctrl+C to stop...");
        // Keep running
        Thread.currentThread().join();
    }
}
