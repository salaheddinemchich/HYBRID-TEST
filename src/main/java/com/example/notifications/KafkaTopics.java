package com.example.notifications;

/** Notifications never owns a topic — it only ever consumes. */
public final class KafkaTopics {

    public static final String PAYMENTS_COMPLETED_GROUP = "payments.completed.notifications";
    public static final String PAYMENTS_REFUNDED_GROUP = "payments.refunded.notifications";

    private KafkaTopics() {
    }
}
