package com.company.hr.employee.application.port;

import com.company.hr.employee.application.command.RecordEmployeeEventCommand;

/** Porta de saída do histórico de eventos ({@code employee_events}). */
public interface EmployeeEventStore {

    /**
     * Grava o evento se o {@code eventId} ainda não existe (idempotente, AC-06).
     *
     * @return {@code true} se gravou; {@code false} se era duplicata
     */
    boolean saveIfAbsent(RecordEmployeeEventCommand event);
}
