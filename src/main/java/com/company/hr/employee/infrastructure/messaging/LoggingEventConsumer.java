package com.company.hr.employee.infrastructure.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Consumidor A (REQ-14): um log estruturado por evento. Nunca loga o bloco {@code data} (PII). */
@Component
@ConditionalOnProperty(name = "hr.consumers.enabled", havingValue = "true", matchIfMissing = true)
class LoggingEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(LoggingEventConsumer.class);

    private final EventEnvelopeParser parser;

    LoggingEventConsumer(EventEnvelopeParser parser) {
        this.parser = parser;
    }

    @KafkaListener(topics = "hr.employee.v1", groupId = "hr-employee-logger")
    void onMessage(String payload) {
        var event = parser.parse(payload);
        log.info("Evento recebido. eventId={} eventType={} aggregateId={} version={} occurredAt={}",
                event.eventId(), event.eventType(), event.aggregateId(), event.version(), event.occurredAt());
    }
}
