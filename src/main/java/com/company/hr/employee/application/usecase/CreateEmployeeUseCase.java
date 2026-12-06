package com.company.hr.employee.application.usecase;

import java.time.Clock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.hr.employee.application.command.CreateEmployeeCommand;
import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeEmailUniquenessService;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.share.application.DomainEventPublisher;

@Service
public class CreateEmployeeUseCase {

    private final EmployeeRepository repository;
    private final EmployeeEmailUniquenessService uniqueness;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    public CreateEmployeeUseCase(EmployeeRepository repository,
                                 EmployeeEmailUniquenessService uniqueness,
                                 DomainEventPublisher eventPublisher,
                                 Clock clock) {
        this.repository = repository;
        this.uniqueness = uniqueness;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Transactional
    public EmployeeId execute(CreateEmployeeCommand command) {
        var email = new Email(command.email());
        uniqueness.ensureUnique(email);

        var employee = Employee.create(EmployeeId.generate(), command.name(), email,
                command.departmentId(), command.positionId(), clock.instant());

        repository.save(employee);
        eventPublisher.publishAll(employee.pullDomainEvents());
        return employee.id();
    }
}