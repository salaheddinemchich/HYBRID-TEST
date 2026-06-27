package com.example.config;

import jakarta.enterprise.context.Dependent;
import jakarta.enterprise.inject.Produces;
import org.springframework.kafka.core.KafkaTemplate;

/**
 * CDI &rarr; Spring bridge. Exposes the Spring-managed {@link KafkaTemplate}
 * as a real, injectable CDI bean — so business code (e.g. {@code OrderPublisher})
 * writes plain {@code @Inject KafkaTemplate<String,String> kafkaTemplate;}
 * instead of reaching for a static accessor on {@link SpringContextBootstrapper}
 * directly. That static-singleton/service-locator call is exactly the
 * anti-pattern CDI/DI exists to avoid; this producer is the one place that
 * crosses the container boundary so nothing else has to.
 *
 * <p>The produced bean must be {@code @Dependent} (CDI's pseudo-scope), not
 * a normal scope like {@code @ApplicationScoped}: normal-scoped beans are
 * injected via a lazily-created client proxy, and Weld can only generate
 * that proxy for a class with a no-arg constructor. {@link KafkaTemplate}
 * has none (only a constructor taking a {@code ProducerFactory}), so
 * {@code @ApplicationScoped} here fails CDI deployment validation with
 * "WELD-001435: not proxyable". {@code @Dependent} sidesteps proxying
 * entirely — it just calls this method directly at each injection point,
 * which still hands back the one Spring-managed singleton every time.
 */
@Dependent
public class SpringBeanBridge {

    @Produces
    @Dependent
    public KafkaTemplate<String, String> kafkaTemplate() {
        return SpringContextBootstrapper.context().getBean(KafkaTemplate.class);
    }
}
