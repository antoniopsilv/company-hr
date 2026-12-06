package com.company.hr.employee.infrastructure.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.kafka.KafkaContainer;

import com.company.hr.support.PostgresTestConfig;

/**
 * Integração PostgreSQL + Kafka reais (Testcontainers) com o agendador do relay ligado.
 * AC-07: o broker é pausado (docker pause) e depois retomado; a porta do container é preservada.
 */
@SpringBootTest(properties = {
        "hr.outbox.relay.enabled=true",
        "hr.outbox.poll-interval=300",
        "hr.outbox.send-timeout=5s",
        "spring.kafka.producer.properties.max.block.ms=2000",
        "spring.kafka.producer.properties.request.timeout.ms=1000",
        "spring.kafka.producer.properties.delivery.timeout.ms=3000",
        "spring.kafka.producer.properties.linger.ms=0"
})
@Import(PostgresTestConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS) // para o agendador ao fim da classe
class OutboxRelayKafkaTest {

    private static final String TOPIC = "hr.employee.v1";

    private static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:3.8.0");

    static {
        KAFKA.start();
    }

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
    }

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void cleanUp() {
        unpauseQuietly();
        jdbc.update("delete from outbox_event");
    }

    @Test
    @DisplayName("REQ-13: Given evento no outbox, When o relay roda, Then chega em hr.employee.v1 com key=aggregateId e published_at é gravado")
    void publishesToKafkaWithAggregateIdAsKey() {
        // Given
        var aggregateId = UUID.randomUUID();
        var eventId = insertPending(aggregateId, "{\"eventType\":\"EmployeeCreated\"}");

        try (var consumer = newConsumer()) {
            // When / Then
            var record = awaitRecordWithKey(consumer, aggregateId.toString());
            assertThat(record.value()).contains("EmployeeCreated");
            await().atMost(Duration.ofSeconds(30)).untilAsserted(
                    () -> assertThat(isPublished(eventId)).isTrue());
        }
    }

    @Test
    @DisplayName("AC-07: Given Kafka indisponível, When há evento pendente, Then permanece pendente e sai quando o Kafka volta")
    void eventStaysPendingWhileKafkaIsDownAndIsDeliveredAfterRecovery() {
        // Given: broker indisponível
        pause();
        var aggregateId = UUID.randomUUID();
        var eventId = insertPending(aggregateId, "{\"eventType\":\"EmployeeCreated\"}");

        // When: o relay tenta por alguns ciclos
        // Then: continua pendente
        await().during(Duration.ofSeconds(4)).atMost(Duration.ofSeconds(15))
                .untilAsserted(() -> assertThat(isPublished(eventId)).isFalse());

        // When: Kafka volta
        unpause();

        // Then: o evento é publicado e marcado
        try (var consumer = newConsumer()) {
            var record = awaitRecordWithKey(consumer, aggregateId.toString());
            assertThat(record.key()).isEqualTo(aggregateId.toString());
        }
        await().atMost(Duration.ofSeconds(60)).untilAsserted(() -> assertThat(isPublished(eventId)).isTrue());
    }

    private UUID insertPending(UUID aggregateId, String payload) {
        var id = UUID.randomUUID();
        jdbc.update("insert into outbox_event (id, aggregate_type, aggregate_id, event_type, payload, created_at) "
                + "values (?, 'Employee', ?, 'EmployeeCreated', ?::jsonb, now())", id, aggregateId, payload);
        return id;
    }

    private boolean isPublished(UUID eventId) {
        return jdbc.queryForObject("select published_at is not null from outbox_event where id = ?",
                Boolean.class, eventId);
    }

    private KafkaConsumer<String, String> newConsumer() {
        var consumer = new KafkaConsumer<String, String>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers(),
                ConsumerConfig.GROUP_ID_CONFIG, "it-" + UUID.randomUUID(),
                ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest",
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class));
        consumer.subscribe(List.of(TOPIC));
        return consumer;
    }

    private ConsumerRecord<String, String> awaitRecordWithKey(KafkaConsumer<String, String> consumer, String key) {
        var found = new AtomicReference<ConsumerRecord<String, String>>();
        await().atMost(Duration.ofSeconds(60)).untilAsserted(() -> {
            for (var record : consumer.poll(Duration.ofMillis(200))) {
                if (key.equals(record.key())) {
                    found.set(record);
                }
            }
            assertThat(found.get()).isNotNull();
        });
        return found.get();
    }

    private static void pause() {
        DockerClientFactory.instance().client().pauseContainerCmd(KAFKA.getContainerId()).exec();
    }

    private static void unpause() {
        DockerClientFactory.instance().client().unpauseContainerCmd(KAFKA.getContainerId()).exec();
    }

    private static void unpauseQuietly() {
        try {
            unpause();
        } catch (RuntimeException ignored) {
            // já estava em execução
        }
    }
}
