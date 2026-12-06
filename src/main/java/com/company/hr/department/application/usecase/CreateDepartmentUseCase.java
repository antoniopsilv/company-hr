package com.company.hr.department.application.usecase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.hr.department.application.command.CreateDepartmentCommand;
import com.company.hr.department.application.exception.DepartmentNameAlreadyInUseException;
import com.company.hr.department.domain.Department;
import com.company.hr.department.domain.DepartmentId;
import com.company.hr.department.domain.DepartmentRepository;

@Service
public class CreateDepartmentUseCase {

    private final DepartmentRepository repository;

    public CreateDepartmentUseCase(DepartmentRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public DepartmentId execute(CreateDepartmentCommand command) {
        var department = Department.create(DepartmentId.generate(), command.name(), command.costCenterCode());
        if (repository.existsByName(department.name())) {
            throw new DepartmentNameAlreadyInUseException(department.name());
        }
        repository.save(department);
        return department.id();
    }
}
