package com.company.hr.employee.infrastructure.outbox;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class OutboxRelayTest {

    private static final Instant NOW = Instant.parse("2026-02-01T09:30:00Z");

    private FakeStore store;
    private FakeSender sender;
    private OutboxRelay relay;

    @BeforeEach
    void setUp() {
        store = new FakeStore();
        sender = new FakeSender();
        relay = new OutboxRelay(store, sender, Clock.fixed(NOW, ZoneOffset.UTC), 2);
    }

    @Test
    @DisplayName("REQ-13: Given eventos pendentes, When o relay roda, Then publica em hr.employee.v1 com key=aggregateId e marca published_at")
    void publishesPendingAndMarksPublished() {
        // Given
        var first = store.add("Employee");

        // When
        int published = relay.relayPending();

        // Then
        assertThat(published).isEqualTo(1);
        assertThat(sender.sent).singleElement().satisfies(message -> {
            assertThat(message.topic()).isEqualTo("hr.employee.v1");
            assertThat(message.key()).isEqualTo(first.aggregateId().toString());
            assertThat(message.payload()).isEqualTo(first.payload());
        });
        assertThat(store.publishedAt).containsEntry(first.id(), NOW);
    }

    @Test
    @DisplayName("REQ-13: Given nada pendente, When o relay roda, Then não publica nada")
    void nothingPendingDoesNothing() {
        assertThat(relay.relayPending()).isZero();
        assertThat(sender.sent).isEmpty();
    }

    @Test
    @DisplayName("REQ-13: Given mais pendentes que o lote, When o relay roda, Then publica só o lote e deixa o resto para o próximo ciclo")
    void respectsBatchSize() {
        // Given
        store.add("Employee");
        store.add("Employee");
        store.add("Employee");

        // When / Then
        assertThat(relay.relayPending()).isEqualTo(2);
        assertThat(store.publishedAt).hasSize(2);
        assertThat(relay.relayPending()).isEqualTo(1);
        assertThat(store.publishedAt).hasSize(3);
    }

    @Test
    @DisplayName("AC-07: Given falha do publisher, When o relay roda, Then o evento permanece pendente e sai quando o publisher volta")
    void failureKeepsEventPendingUntilRecovery() {
        // Given
        var event = store.add("Employee");
        sender.failing = true;

        // When
        int whileDown = relay.relayPending();

        // Then
        assertThat(whileDown).isZero();
        assertThat(store.publishedAt).isEmpty();

        // When: Kafka volta
        sender.failing = false;
        int afterRecovery = relay.relayPending();

        // Then
        assertThat(afterRecovery).isEqualTo(1);
        assertThat(store.publishedAt).containsKey(event.id());
    }

    @Test
    @DisplayName("AC-07: Given falha no segundo evento, When o relay roda, Then o primeiro é marcado e o segundo e os seguintes ficam pendentes (ordem preservada)")
    void failureStopsBatchPreservingOrder() {
        // Given
        var first = store.add("Employee");
        var second = store.add("Employee");
        sender.failOnCall = 2;

        // When
        int published = relay.relayPending();

        // Then
        assertThat(published).isEqualTo(1);
        assertThat(store.publishedAt).containsOnlyKeys(first.id());
        assertThat(store.publishedAt).doesNotContainKey(second.id());
        assertThat(sender.attempts).isEqualTo(2);
    }

    record Sent(String topic, String key, String payload) { }

    static final class FakeSender implements OutboxEventSender {
        final List<Sent> sent = new ArrayList<>();
        boolean failing;
        int failOnCall = -1;
        int attempts;

        @Override
        public void send(String topic, String key, String payload) {
            attempts++;
            if (failing || attempts == failOnCall) {
                throw new IllegalStateException("kafka indisponível");
            }
            sent.add(new Sent(topic, key, payload));
        }
    }

    static final class FakeStore implements OutboxStore {
        final List<PendingOutboxEvent> events = new ArrayList<>();
        final Map<UUID, Instant> publishedAt = new HashMap<>();

        PendingOutboxEvent add(String aggregateType) {
            var event = new PendingOutboxEvent(UUID.randomUUID(), aggregateType, UUID.randomUUID(),
                    "EmployeeCreated", "{\"n\":" + events.size() + "}");
            events.add(event);
            return event;
        }

        @Override
        public List<PendingOutboxEvent> lockPending(int limit) {
            return events.stream().filter(e -> !publishedAt.containsKey(e.id())).limit(limit).toList();
        }

        @Override
        public void markPublished(UUID id, Instant when) {
            publishedAt.put(id, when);
        }
    }
}
