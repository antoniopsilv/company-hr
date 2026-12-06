package com.company.hr.employee.application.usecase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.hr.employee.application.command.RecordEmployeeEventCommand;
import com.company.hr.employee.application.port.EmployeeEventStore;

/** Registra o evento no histórico de forma idempotente (REQ-15, AC-06). */
@Service
public class RecordEmployeeEventUseCase {

    private final EmployeeEventStore store;

    public RecordEmployeeEventUseCase(EmployeeEventStore store) {
        this.store = store;
    }

    /** @return {@code true} se gravou; {@code false} se o evento já estava registrado */
    @Transactional
    public boolean execute(RecordEmployeeEventCommand command) {
        return store.saveIfAbsent(command);
    }
}
