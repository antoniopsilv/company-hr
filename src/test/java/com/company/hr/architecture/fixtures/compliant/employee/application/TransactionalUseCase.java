package com.company.hr.architecture.fixtures.compliant.employee.application;

import org.springframework.transaction.annotation.Transactional;

import com.company.hr.architecture.fixtures.compliant.department.domain.DepartmentRepository;

/** Fixture em conformidade: {@code @Transactional} em application, usando só o domain de outro módulo. */
@Transactional
public class TransactionalUseCase {

    private final DepartmentRepository departments;

    public TransactionalUseCase(DepartmentRepository departments) {
        this.departments = departments;
    }

    @Transactional
    public DepartmentRepository departments() {
        return departments;
    }
}
