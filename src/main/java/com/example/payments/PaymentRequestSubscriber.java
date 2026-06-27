package com.example.payments;

import com.example.config.CdiLookup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Payments' own consumer group on the orders.created topic — takes payment
 * for every order and publishes the result. A Spring bean (not CDI): it
 * reaches into CDI via {@link CdiLookup} to persist to {@link PaymentStore},
 * but publishes the resulting event with its own Spring {@code @Autowired}
 * {@link KafkaTemplate} directly — no CDI bridge needed for that half, since
 * both this listener and the KafkaTemplate bean already live in the same
 * Spring context.
 */
@Slf4j
@Component
public class PaymentRequestSubscriber {

    private static final double UNIT_PRICE = 9.99;

    private final KafkaTemplate<String, String> kafkaTemplate;

    public PaymentRequestSubscriber(KafkaTemplate<String, String> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @KafkaListener(topics = com.example.orders.KafkaTopics.ORDERS_TOPIC, groupId = KafkaTopics.ORDERS_CREATED_GROUP)
    public void handle(String payload) {
        OrderCreatedEvent order = OrderCreatedEvent.fromMessage(payload);
        Payment payment = new Payment(UUID.randomUUID().toString(), order.id(), order.quantity() * UNIT_PRICE, "COMPLETED");
        CdiLookup.get(PaymentStore.class).save(payment);
        log.info("Publishing payment {} to topic {}", payment.id(), KafkaTopics.PAYMENTS_COMPLETED_TOPIC);
        kafkaTemplate.send(KafkaTopics.PAYMENTS_COMPLETED_TOPIC, payment.orderId(), payment.toMessage());
        log.info("Took payment {} for order {}", payment.id(), order.id());
    }
}
