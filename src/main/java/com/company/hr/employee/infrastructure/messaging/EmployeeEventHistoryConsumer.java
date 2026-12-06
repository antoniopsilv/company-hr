package com.company.hr.employee.infrastructure.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.company.hr.employee.application.command.RecordEmployeeEventCommand;
import com.company.hr.employee.application.usecase.RecordEmployeeEventUseCase;

/** Consumidor B (REQ-15): grava o histórico em {@code employee_events}, idempotente por eventId (AC-06). */
@Component
@ConditionalOnProperty(name = "hr.consumers.enabled", havingValue = "true", matchIfMissing = true)
class EmployeeEventHistoryConsumer {

    private static final Logger log = LoggerFactory.getLogger(EmployeeEventHistoryConsumer.class);

    private final EventEnvelopeParser parser;
    private final RecordEmployeeEventUseCase recordEvent;

    EmployeeEventHistoryConsumer(EventEnvelopeParser parser, RecordEmployeeEventUseCase recordEvent) {
        this.parser = parser;
        this.recordEvent = recordEvent;
    }

    @KafkaListener(topics = "hr.employee.v1", groupId = "hr-employee-history")
    void onMessage(String payload) {
        var event = parser.parse(payload);
        boolean recorded = recordEvent.execute(new RecordEmployeeEventCommand(
                event.eventId(), event.aggregateId(), event.eventType(), payload, event.occurredAt()));
        if (!recorded) {
            log.info("Evento duplicado ignorado. eventId={} aggregateId={}", event.eventId(), event.aggregateId());
        }
    }
}
