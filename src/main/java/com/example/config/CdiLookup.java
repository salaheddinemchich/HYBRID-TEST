package com.example.config;

import jakarta.enterprise.inject.spi.CDI;

/**
 * Spring &rarr; CDI bridge, the mirror of {@link SpringBeanBridge}. The
 * {@code @KafkaListener} beans below live in the manually-bootstrapped Spring
 * context, not the CDI container, so they can't {@code @Inject} CDI beans
 * like {@code OrderStore}/{@code PaymentStore} directly. {@link CDI#current()}
 * is the standard Jakarta CDI API for reaching into the active CDI container
 * from non-CDI-managed code — this is the official escape hatch, not a hack.
 */
public final class CdiLookup {

    private CdiLookup() {
    }

    public static <T> T get(Class<T> type) {
        return CDI.current().select(type).get();
    }
}
