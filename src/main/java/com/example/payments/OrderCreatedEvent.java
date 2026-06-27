package com.example.payments;

/**
 * Payments' own view of the order-created wire message — duplicated from
 * {@code com.example.orders.Order} on purpose, same as kb-test.
 */
public record OrderCreatedEvent(String id, String product, int quantity) {

    public static OrderCreatedEvent fromMessage(String message) {
        String[] parts = message.split("\\|");
        return new OrderCreatedEvent(parts[0], parts[1], Integer.parseInt(parts[2]));
    }
}
