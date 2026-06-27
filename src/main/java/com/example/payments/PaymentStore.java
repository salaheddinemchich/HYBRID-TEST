package com.example.payments;

import jakarta.enterprise.context.ApplicationScoped;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory payment store — a CDI bean, read by {@link PaymentResource} and
 * written by the Spring-managed {@link PaymentRequestSubscriber} via
 * {@link com.example.config.CdiLookup}.
 */
@ApplicationScoped
public class PaymentStore {

    private final Map<String, Payment> byOrderId = new ConcurrentHashMap<>();

    public void save(Payment payment) {
        byOrderId.put(payment.orderId(), payment);
    }

    public Payment findByOrderId(String orderId) {
        return byOrderId.get(orderId);
    }
}
