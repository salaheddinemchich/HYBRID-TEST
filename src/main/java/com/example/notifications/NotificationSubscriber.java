package com.example.notifications;

import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * A minimal external-client stand-in: consumes only, never publishes, never
 * touches CDI state — so unlike the other two listeners, this one needs no
 * bridge at all, just plain {@code @KafkaListener}.
 */
@Slf4j
@Component
public class NotificationSubscriber {

    @KafkaListener(
            topics = com.example.payments.KafkaTopics.PAYMENTS_COMPLETED_TOPIC,
            groupId = KafkaTopics.PAYMENTS_COMPLETED_GROUP)
    public void onPaymentCompleted(String payload) {
        log.info("Notifying customer: payment completed — {}", payload);
    }

    @KafkaListener(
            topics = com.example.payments.KafkaTopics.PAYMENTS_REFUNDED_TOPIC,
            groupId = KafkaTopics.PAYMENTS_REFUNDED_GROUP)
    public void onPaymentRefunded(String payload) {
        log.info("Notifying customer: payment refunded — {}", payload);
    }
}
