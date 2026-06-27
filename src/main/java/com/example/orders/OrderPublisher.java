package com.example.orders;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * Publishes orders to Kafka. {@code kafkaTemplate} is injected via plain CDI
 * {@code @Inject} — {@link com.example.config.SpringBeanBridge} is what
 * makes the Spring-managed bean resolvable here at all.
 */
@Slf4j
@ApplicationScoped
public class OrderPublisher {

    @Inject
    KafkaTemplate<String, String> kafkaTemplate;

    public void publish(Order order) {
        log.info("Publishing order {} to topic {}", order.id(), KafkaTopics.ORDERS_TOPIC);
        kafkaTemplate.send(KafkaTopics.ORDERS_TOPIC, order.id(), order.toMessage());
    }
}
