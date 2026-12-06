package com.company.hr.employee.infrastructure.outbox;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** Porta de leitura/marcação do outbox usada pelo relay. */
interface OutboxStore {

    /** Pendentes em ordem (created_at, id), travados para esta transação (SKIP LOCKED). */
    List<PendingOutboxEvent> lockPending(int limit);

    void markPublished(UUID id, Instant when);
}
