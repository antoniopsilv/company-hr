package com.company.hr.employee.infrastructure.outbox;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Entidade JPA da tabela {@code outbox_event}. O relay (T07) preenche {@code published_at}. */
@Entity
@Table(name = "outbox_event")
class OutboxEventJpaEntity {

    @Id
    private UUID id;

    @Column(name = "aggregate_type", nullable = false, length = 60)
    private String aggregateType;

    @Column(name = "aggregate_id", nullable = false)
    private UUID aggregateId;

    @Column(name = "event_type", nullable = false, length = 60)
    private String eventType;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "payload", nullable = false)
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected OutboxEventJpaEntity() {
    }

    OutboxEventJpaEntity(OutboxMessage message) {
        this.id = message.id();
        this.aggregateType = message.aggregateType();
        this.aggregateId = message.aggregateId();
        this.eventType = message.eventType();
        this.payload = message.payload();
        this.createdAt = message.createdAt();
    }
}
