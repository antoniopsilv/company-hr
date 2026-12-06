package com.company.hr.employee.infrastructure.outbox;

import java.time.Clock;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Publica no Kafka os eventos pendentes do outbox (ADR-0002, REQ-13). Entrega at-least-once:
 * {@code published_at} só é gravado após a confirmação do broker; falha mantém o evento pendente (AC-07).
 */
@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxStore store;
    private final OutboxEventSender sender;
    private final Clock clock;
    private final int batchSize;

    OutboxRelay(OutboxStore store, OutboxEventSender sender, Clock clock,
                @Value("${hr.outbox.batch-size:50}") int batchSize) {
        this.store = store;
        this.sender = sender;
        this.clock = clock;
        this.batchSize = batchSize;
    }

    /** Um ciclo do relay. Devolve quantos eventos foram publicados e marcados. */
    @Transactional
    public int relayPending() {
        int published = 0;
        for (var event : store.lockPending(batchSize)) {
            // MDC: com logging estruturado, eventId e aggregateId viram campos do JSON.
            try (var eventId = MDC.putCloseable("eventId", event.id().toString());
                 var aggregateId = MDC.putCloseable("aggregateId", event.aggregateId().toString())) {
                try {
                    sender.send(topicFor(event), event.aggregateId().toString(), event.payload());
                } catch (RuntimeException ex) {
                    // Para o lote: os seguintes dependem da ordem; tudo permanece pendente.
                    log.warn("Falha ao publicar evento; permanece pendente. eventId={} aggregateId={} causa={}",
                            event.id(), event.aggregateId(), ex.toString());
                    break;
                }
                store.markPublished(event.id(), clock.instant());
                published++;
                log.info("Evento publicado. eventId={} aggregateId={} eventType={}",
                        event.id(), event.aggregateId(), event.eventType());
            }
        }
        return published;
    }

    private static String topicFor(PendingOutboxEvent event) {
        return "hr." + event.aggregateType().toLowerCase(java.util.Locale.ROOT) + ".v1";
    }
}
