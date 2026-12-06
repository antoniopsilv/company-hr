package com.company.hr.employee.infrastructure.outbox;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.company.hr.share.application.DomainEventPublisher;
import com.company.hr.share.domain.DomainEvent;

/**
 * Adapter da porta {@link DomainEventPublisher}: grava no outbox, nunca no Kafka (ADR-0002).
 * MANDATORY: só participa da transação do caso de uso (REQ-12, AC-05).
 */
@Component
public class EmployeeOutboxPublisher implements DomainEventPublisher {

    private final EmployeeEventSerializer serializer;
    private final OutboxEventJpaRepository outbox;

    EmployeeOutboxPublisher(EmployeeEventSerializer serializer, OutboxEventJpaRepository outbox) {
        this.serializer = serializer;
        this.outbox = outbox;
    }

    @Override
    @Transactional(propagation = Propagation.MANDATORY)
    public void publishAll(List<DomainEvent> events) {
        var entities = events.stream()
                .map(serializer::serialize)
                .map(OutboxEventJpaEntity::new)
                .toList();
        outbox.saveAll(entities);
    }
}
