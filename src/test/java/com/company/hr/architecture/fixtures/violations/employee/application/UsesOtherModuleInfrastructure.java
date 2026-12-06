package com.company.hr.architecture.fixtures.violations.employee.application;

import com.company.hr.architecture.fixtures.violations.department.infrastructure.DepartmentAdapter;

/** Fixture que viola de propósito: um módulo dependendo da infraestrutura de outro. Não é um bean. */
public class UsesOtherModuleInfrastructure {

    private final DepartmentAdapter adapter = new DepartmentAdapter();

    public DepartmentAdapter adapter() {
        return adapter;
    }
}
