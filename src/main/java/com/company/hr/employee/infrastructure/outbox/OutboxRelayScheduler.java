package com.company.hr.employee.infrastructure.outbox;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** Dispara o relay periodicamente. Desligável por {@code hr.outbox.relay.enabled=false}. */
@Component
@EnableScheduling
@ConditionalOnProperty(name = "hr.outbox.relay.enabled", havingValue = "true", matchIfMissing = true)
class OutboxRelayScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelayScheduler.class);

    private final OutboxRelay relay;

    OutboxRelayScheduler(OutboxRelay relay) {
        this.relay = relay;
    }

    @Scheduled(fixedDelayString = "${hr.outbox.poll-interval:1000}")
    void tick() {
        try {
            relay.relayPending();
        } catch (RuntimeException ex) {
            log.error("Ciclo do relay falhou; será tentado novamente. causa={}", ex.toString());
        }
    }
}
