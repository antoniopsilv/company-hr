package com.company.hr.employee.infrastructure.outbox;

import java.time.Duration;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

/** Único ponto que usa {@code KafkaTemplate}: use cases nunca publicam direto (ADR-0002). */
@Component
class KafkaOutboxEventSender implements OutboxEventSender {

    private final KafkaTemplate<String, String> kafka;
    private final Duration sendTimeout;

    KafkaOutboxEventSender(KafkaTemplate<String, String> kafka,
                           @Value("${hr.outbox.send-timeout:5s}") Duration sendTimeout) {
        this.kafka = kafka;
        this.sendTimeout = sendTimeout;
    }

    @Override
    public void send(String topic, String key, String payload) {
        try {
            kafka.send(topic, key, payload).get(sendTimeout.toMillis(), java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrompido ao publicar no Kafka", ex);
        } catch (ExecutionException | TimeoutException ex) {
            throw new IllegalStateException("Kafka não confirmou a publicação", ex);
        }
    }
}
