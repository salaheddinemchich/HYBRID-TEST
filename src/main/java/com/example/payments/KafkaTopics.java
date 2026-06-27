package com.example.payments;

/** Topic/group-id names payments owns — mirrors orders.KafkaTopics. */
public final class KafkaTopics {

    /** Payments' own consumer group on orders' orders.created topic. */
    public static final String ORDERS_CREATED_GROUP = "orders.created.payments";

    /** Topic published once a payment is taken. */
    public static final String PAYMENTS_COMPLETED_TOPIC = "payments.completed";

    /** Topic published when a completed payment is refunded. */
    public static final String PAYMENTS_REFUNDED_TOPIC = "payments.refunded";

    private KafkaTopics() {
    }
}
