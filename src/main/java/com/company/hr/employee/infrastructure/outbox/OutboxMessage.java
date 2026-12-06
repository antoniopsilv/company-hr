package com.company.hr.employee.infrastructure.outbox;

import java.time.Instant;
import java.util.UUID;

/** Linha pronta para gravar em {@code outbox_event}. */
public record OutboxMessage(
        UUID id,
        String aggregateType,
        UUID aggregateId,
        String eventType,
        String payload,
        Instant createdAt) {
}
