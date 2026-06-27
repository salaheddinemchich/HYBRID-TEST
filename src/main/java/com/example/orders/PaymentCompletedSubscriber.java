package com.example.orders;

import com.example.config.CdiLookup;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Reacts to payment completion by marking the order PAID — orders' own
 * consumer group on payments' payments.completed topic. This is a Spring
 * bean (lives in the manual Spring context, not CDI), but {@link OrderStore}
 * is a CDI bean, so it has to cross the container boundary via
 * {@link CdiLookup} to update it — the Spring-to-CDI mirror of
 * {@link com.example.config.SpringBeanBridge}'s CDI-to-Spring direction.
 */
@Slf4j
@Component
public class PaymentCompletedSubscriber {

    @KafkaListener(
            topics = com.example.payments.KafkaTopics.PAYMENTS_COMPLETED_TOPIC,
            groupId = KafkaTopics.PAYMENTS_COMPLETED_GROUP)
    public void handle(String payload) {
        PaymentCompletedEvent event = PaymentCompletedEvent.fromMessage(payload);
        CdiLookup.get(OrderStore.class).markPaid(event.orderId());
        log.info("Order {} marked PAID (payment {})", event.orderId(), event.paymentId());
    }
}
