package com.example.orders;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * Orders' own consumer group on its own topic — a plain Spring bean (NOT a
 * CDI bean: {@code @Component}, not {@code @ApplicationScoped}). Registered
 * into the manually-bootstrapped Spring context via
 * {@link com.example.config.SpringKafkaConfig}'s {@code @ComponentScan},
 * which is what makes {@code @KafkaListener} below actually get wired up.
 */
@Slf4j
@Component
public class OrderSubscriber {

    @KafkaListener(
            topics = KafkaTopics.ORDERS_TOPIC,
            groupId = KafkaTopics.ORDERS_PROCESSOR_GROUP)
    public void handle(String payload) {
        Order order = Order.fromMessage(payload);
        log.info("Processing order {} ({} x{})", order.id(), order.product(), order.quantity());
    }
}
