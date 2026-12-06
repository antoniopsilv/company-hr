package com.company.hr.employee.domain;

import java.time.Instant;
import java.util.UUID;

final class EmployeeFixtures {

    static final Instant NOW = Instant.parse("2026-01-10T12:00:00Z");

    private EmployeeFixtures() {}

    static Employee newEmployee() {
        return Employee.create(
                EmployeeId.generate(),
                "Ana Souza",
                new Email("ana.souza@company.com"),
                UUID.randomUUID(),
                UUID.randomUUID(),
                NOW);
    }

    /** Colaborador ativo já "persistido": sem eventos pendentes. */
    static Employee activeEmployee() {
        var employee = newEmployee();
        employee.pullDomainEvents();
        return employee;
    }
}