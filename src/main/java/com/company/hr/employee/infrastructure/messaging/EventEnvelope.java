package com.company.hr.employee.infrastructure.messaging;

import java.time.Instant;
import java.util.UUID;

/** Cabeçalho do envelope v1 (docs/spec.md); o bloco {@code data} é propositalmente ignorado. */
record EventEnvelope(UUID eventId, String eventType, int version, Instant occurredAt, UUID aggregateId) {
}
