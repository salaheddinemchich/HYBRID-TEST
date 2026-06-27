package com.example.orders;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory order status tracker — a CDI bean, read by {@link OrderResource}
 * and written by the Spring-managed {@link PaymentCompletedSubscriber} via
 * {@link com.example.config.CdiLookup}.
 */
@ApplicationScoped
public class OrderStore {

    public enum Status { CREATED, PAID }
    private final Map<String, Status> statuses = new ConcurrentHashMap<>();

    public void markCreated(String orderId) {
        statuses.put(orderId, Status.CREATED);
    }

    public void markPaid(String orderId) {
        statuses.put(orderId, Status.PAID);
    }

    public Status statusOf(String orderId) {
        return statuses.get(orderId);
    }
}
