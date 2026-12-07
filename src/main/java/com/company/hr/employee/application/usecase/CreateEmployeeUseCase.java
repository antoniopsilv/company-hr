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
import com.company.hr.position.domain.PositionLevel;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.share.application.ApplicationException;
import com.company.hr.share.application.DomainEventPublisher;
import com.company.hr.share.domain.DomainException;

@Service
public class CreateEmployeeUseCase {

    public static final String DEPARTMENT_REFERENCE_REQUIRED = "DEPARTMENT_REFERENCE_REQUIRED";
    public static final String POSITION_REFERENCE_REQUIRED = "POSITION_REFERENCE_REQUIRED";
    public static final String POSITION_LEVEL_REQUIRED = "POSITION_LEVEL_REQUIRED";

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
        var departmentId = resolveDepartmentId(command);
        var positionId = resolvePositionId(command);
        uniqueness.ensureUnique(email);

        var employee = Employee.create(EmployeeId.generate(), command.name(), email,
                departmentId, positionId, clock.instant());

        repository.save(employee);
        eventPublisher.publishAll(employee.pullDomainEvents());
        return employee.id();
    }

    /**
     * REQ-16: id tem prioridade quando informado; senão resolve pelo nome do departamento
     * (único no schema, ADR/spec). Aditivo: comportamento por id (REQ-03) inalterado.
     */
    private UUID resolveDepartmentId(CreateEmployeeCommand command) {
        if (command.departmentId() != null) {
            if (departments.findById(new DepartmentId(command.departmentId())).isEmpty()) {
                throw new DomainException("DEPARTMENT_NOT_FOUND", "Departamento inexistente");
            }
            return command.departmentId();
        }
        if (command.departmentName() == null || command.departmentName().isBlank()) {
            throw new ApplicationException(DEPARTMENT_REFERENCE_REQUIRED,
                    "Informe departmentId ou departmentName");
        }
        return departments.findByName(command.departmentName().trim())
                .orElseThrow(() -> new DomainException("DEPARTMENT_NOT_FOUND", "Departamento inexistente"))
                .id().value();
    }

    /**
     * REQ-16: id tem prioridade quando informado; senão resolve por título + nível do cargo
     * (título sozinho não é único no schema). Aditivo: comportamento por id (REQ-03) inalterado.
     */
    private UUID resolvePositionId(CreateEmployeeCommand command) {
        if (command.positionId() != null) {
            if (positions.findById(new PositionId(command.positionId())).isEmpty()) {
                throw new DomainException("POSITION_NOT_FOUND", "Cargo inexistente");
            }
            return command.positionId();
        }
        if (command.positionTitle() == null || command.positionTitle().isBlank()) {
            throw new ApplicationException(POSITION_REFERENCE_REQUIRED,
                    "Informe positionId ou positionTitle + positionLevel");
        }
        if (command.positionLevel() == null || command.positionLevel().isBlank()) {
            throw new ApplicationException(POSITION_LEVEL_REQUIRED,
                    "positionLevel é obrigatório quando positionTitle é informado (título sozinho não é único)");
        }
        var level = PositionLevel.parse(command.positionLevel());
        var matches = positions.findAllByTitleAndLevel(command.positionTitle().trim(), level);
        if (matches.isEmpty()) {
            throw new DomainException("POSITION_NOT_FOUND", "Cargo inexistente");
        }
        if (matches.size() > 1) {
            throw new DomainException("POSITION_AMBIGUOUS",
                    "Há mais de um cargo com esse título e nível; informe positionId");
        }
        return matches.get(0).id().value();
    }
}