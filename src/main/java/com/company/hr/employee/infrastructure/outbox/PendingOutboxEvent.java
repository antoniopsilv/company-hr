package com.company.hr.employee.infrastructure.outbox;

import java.util.UUID;

/** Evento do outbox ainda não publicado. */
record PendingOutboxEvent(UUID id, String aggregateType, UUID aggregateId, String eventType, String payload) {
}
