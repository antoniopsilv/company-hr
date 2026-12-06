package com.company.hr.employee.application.usecase;

import java.time.Clock;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.hr.department.domain.DepartmentId;
import com.company.hr.department.domain.DepartmentRepository;
import com.company.hr.employee.application.command.CreateEmployeeCommand;
import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeEmailUniquenessService;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.position.domain.PositionId;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.share.application.DomainEventPublisher;
import com.company.hr.share.domain.DomainException;

@Service
public class CreateEmployeeUseCase {

    private final EmployeeRepository repository;
    private final EmployeeEmailUniquenessService uniqueness;
    private final DepartmentRepository departments;
    private final PositionRepository positions;
    private final DomainEventPublisher eventPublisher;
    private final Clock clock;

    public CreateEmployeeUseCase(EmployeeRepository repository,
                                 EmployeeEmailUniquenessService uniqueness,
                                 DepartmentRepository departments,
                                 PositionRepository positions,
                                 DomainEventPublisher eventPublisher,
                                 Clock clock) {
        this.repository = repository;
        this.uniqueness = uniqueness;
        this.departments = departments;
        this.positions = positions;
        this.eventPublisher = eventPublisher;
        this.clock = clock;
    }

    @Transactional
    public EmployeeId execute(CreateEmployeeCommand command) {
        var email = new Email(command.email());
        ensureReferencesExist(command.departmentId(), command.positionId());
        uniqueness.ensureUnique(email);

        var employee = Employee.create(EmployeeId.generate(), command.name(), email,
                command.departmentId(), command.positionId(), clock.instant());

        repository.save(employee);
        eventPublisher.publishAll(employee.pullDomainEvents());
        return employee.id();
    }

    private void ensureReferencesExist(UUID departmentId, UUID positionId) {
        if (departmentId == null || departments.findById(new DepartmentId(departmentId)).isEmpty()) {
            throw new DomainException("DEPARTMENT_NOT_FOUND", "Departamento inexistente");
        }
        if (positionId == null || positions.findById(new PositionId(positionId)).isEmpty()) {
            throw new DomainException("POSITION_NOT_FOUND", "Cargo inexistente");
        }
    }
}