package com.example.payments;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;

/** Publishes payment lifecycle events. {@code kafkaTemplate} crosses into CDI via SpringBeanBridge. */
@Slf4j
@ApplicationScoped
public class PaymentPublisher {

    @Inject
    KafkaTemplate<String, String> kafkaTemplate;

    public void publishCompleted(Payment payment) {
        log.info("Publishing payment {} to topic {}", payment.id(), KafkaTopics.PAYMENTS_COMPLETED_TOPIC);
        kafkaTemplate.send(KafkaTopics.PAYMENTS_COMPLETED_TOPIC, payment.orderId(), payment.toMessage());
    }

    public void publishRefunded(Payment payment) {
        log.info("Publishing refund {} to topic {}", payment.id(), KafkaTopics.PAYMENTS_REFUNDED_TOPIC);
        kafkaTemplate.send(KafkaTopics.PAYMENTS_REFUNDED_TOPIC, payment.orderId(), payment.toMessage());
    }
}
