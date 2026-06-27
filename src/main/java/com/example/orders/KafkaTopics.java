package com.example.orders;

/**
 * Topic/group-id names orders owns — the Kafka equivalent of kb-test's
 * {@code PubSubConfig}. A Kafka {@code groupId} replaces a Pub/Sub
 * subscription name; same literal string values as kb-test's subscriptions
 * so the two fixtures stay directly comparable.
 */
public final class KafkaTopics {

    /** Topic orders publishes order-placed events to. */
    public static final String ORDERS_TOPIC = "orders.created";

    /** Orders' own consumer group on its own topic. */
    public static final String ORDERS_PROCESSOR_GROUP = "orders.created.processor";

    /** Orders' own consumer group on payments' payments.completed topic. */
    public static final String PAYMENTS_COMPLETED_GROUP = "payments.completed.orders";

    private KafkaTopics() {
    }
}
