package com.company.hr.employee.application.command;

import static java.util.Objects.requireNonNull;

import java.time.Instant;
import java.util.UUID;

/** Evento do colaborador recebido do tópico, a ser registrado no histórico. */
public record RecordEmployeeEventCommand(UUID eventId, UUID employeeId, String eventType,
                                         String payload, Instant occurredAt) {

    public RecordEmployeeEventCommand {
        requireNonNull(eventId, "eventId é obrigatório");
        requireNonNull(employeeId, "employeeId é obrigatório");
        requireNonNull(eventType, "eventType é obrigatório");
        requireNonNull(payload, "payload é obrigatório");
        requireNonNull(occurredAt, "occurredAt é obrigatório");
    }
}
