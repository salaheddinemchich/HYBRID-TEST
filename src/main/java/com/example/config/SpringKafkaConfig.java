package com.example.config;

import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaAdmin;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

/**
 * Plain Spring Framework config — no Spring Boot anywhere. {@code @EnableKafka}
 * is what actually registers the {@code KafkaListenerAnnotationBeanPostProcessor}
 * that scans this context for {@code @KafkaListener} methods; that's the whole
 * mechanism Spring Boot normally auto-configures for you. {@code @ComponentScan}
 * is restricted to the four {@code @Component}-annotated listener beans below —
 * it will NOT pick up the CDI {@code @ApplicationScoped} beans living in the
 * same packages, since those carry no Spring annotations.
 *
 * <p>{@code @PropertySource} + the {@code PropertySourcesPlaceholderConfigurer}
 * bean below are what make {@code application.properties} get loaded and
 * {@code @Value} placeholders resolve at all — Spring Boot registers both of
 * these for you automatically; plain Spring Framework does not.
 *
 * <p>{@code KafkaAdmin} + the {@code NewTopic} beans below replace the manual
 * {@code kafka-topics.sh --create} step: Spring Kafka creates any {@code NewTopic}
 * bean that doesn't already exist on the broker during context startup
 * ({@code KafkaAdmin} hooks in while singletons are being instantiated, which
 * runs before the {@code @KafkaListener} containers start consuming on
 * {@code ContextRefreshedEvent}) — idempotent, so it's safe to leave running
 * on every boot. Consumers never auto-create topics themselves (Kafka clients
 * deliberately set {@code allowAutoTopicCreation=false} on consumer-side
 * metadata requests, to stop a typo'd topic name from silently creating
 * garbage); only an explicit admin call or a producer's first publish does,
 * and we don't want to wait for the first publish to happen lazily.
 */
@Configuration
@EnableKafka
@PropertySource("classpath:application.properties")
@ComponentScan(basePackages = {
        "com.example.orders",
        "com.example.payments",
        "com.example.notifications",
})
public class SpringKafkaConfig {

    @Value("${kafka.bootstrap-servers}")
    private String bootstrapServers;

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    @Bean
    public KafkaAdmin kafkaAdmin() {
        Map<String, Object> configs = new HashMap<>();
        configs.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        return new KafkaAdmin(configs);
    }

    @Bean
    public NewTopic ordersCreatedTopic() {
        return new NewTopic(
                com.example.orders.KafkaTopics.ORDERS_TOPIC,
                1,
                (short) 1);
    }

    @Bean
    public NewTopic paymentsCompletedTopic() {
        return new NewTopic(
                com.example.payments.KafkaTopics.PAYMENTS_COMPLETED_TOPIC,
                1,
                (short) 1);
    }

    @Bean
    public NewTopic paymentsRefundedTopic() {
        return new NewTopic(
                com.example.payments.KafkaTopics.PAYMENTS_REFUNDED_TOPIC,
                1,
                (short) 1);
    }

    @Bean
    public ProducerFactory<String, String> producerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<String, String> kafkaTemplate(ProducerFactory<String, String> producerFactory) {
        return new KafkaTemplate<>(producerFactory);
    }

    @Bean
    public ConsumerFactory<String, String> consumerFactory() {
        Map<String, Object> props = new HashMap<>();
        props.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        props.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        props.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, true);
        return new DefaultKafkaConsumerFactory<>(props);
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<String, String> kafkaListenerContainerFactory(ConsumerFactory<String, String> consumerFactory) {
        ConcurrentKafkaListenerContainerFactory<String, String> factory = new ConcurrentKafkaListenerContainerFactory<>();
        factory.setConsumerFactory(consumerFactory);
        return factory;
    }
}
