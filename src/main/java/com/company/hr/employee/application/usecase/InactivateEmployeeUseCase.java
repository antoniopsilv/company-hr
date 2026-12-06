package com.company.hr.employee.application.usecase;

import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.hr.employee.application.command.InactivateEmployeeCommand;
import com.company.hr.employee.application.exception.EmployeeNotFoundException;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.share.application.DomainEventPublisher;

@Service
public class InactivateEmployeeUseCase {

    private final EmployeeRepository repository;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    public InactivateEmployeeUseCase(EmployeeRepository repository,
                                     DomainEventPublisher eventPublisher,
                                     Clock clock) {
        this.repository = repository;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Transactional
    public void execute(InactivateEmployeeCommand command) {
        var id = new EmployeeId(command.employeeId());
        var employee = repository.findById(id).orElseThrow(() -> new EmployeeNotFoundException(id));

        employee.inactivate(clock.instant());

        var events = employee.pullDomainEvents();
        if (events.isEmpty()) {
            return; // já inativo: idempotente, sem escrita nem evento (AC-03)
        }
        repository.save(employee);
        eventPublisher.publishAll(events);
    }
}
