package com.example.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Owns the lifecycle of the manually-created Spring {@code ApplicationContext}
 * that lives alongside Jakarta EE's own CDI container. There is no Spring Boot
 * involved — {@link AnnotationConfigApplicationContext}'s constructor already
 * scans {@link SpringKafkaConfig} and calls {@code refresh()} itself, which is
 * the point at which {@code @EnableKafka}'s post-processor registers every
 * {@code @KafkaListener} method found via {@code @ComponentScan}.
 *
 * <p>Started by {@link AppStartupListener#contextInitialized} and stopped by
 * {@link AppStartupListener#contextDestroyed}. Closing it on shutdown matters:
 * without it, an app-server hot-redeploy (Payara/WildFly routinely redeploy
 * without restarting the JVM) leaks this context and its Kafka consumer
 * poll threads on every redeploy.
 */
@Slf4j
public final class SpringContextBootstrapper {

    private static volatile AnnotationConfigApplicationContext context;

    private SpringContextBootstrapper() {
    }

    public static synchronized void start() {
        if (context != null) {
            log.warn("Spring context already started — ignoring duplicate start()");
            return;
        }
        log.info("Bootstrapping manual Spring ApplicationContext for spring-kafka");
        context = new AnnotationConfigApplicationContext(SpringKafkaConfig.class);
        log.info("Spring ApplicationContext ready — @KafkaListener beans registered");
    }

    public static synchronized void stop() {
        if (context == null) return;
        log.info("Closing manual Spring ApplicationContext");
        context.close();
        context = null;
    }

    public static AnnotationConfigApplicationContext context() {
        AnnotationConfigApplicationContext ctx = context;
        if (ctx == null) {
            throw new IllegalStateException("Spring context not started — AppStartupListener.contextInitialized must run first");
        } return ctx;
    }
}
