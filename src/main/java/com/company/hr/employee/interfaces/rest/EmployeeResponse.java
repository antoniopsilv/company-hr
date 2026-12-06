package com.company.hr.employee.interfaces.rest;

import java.time.Instant;
import java.util.UUID;

import com.company.hr.employee.domain.Employee;

public record EmployeeResponse(UUID id, String name, String email, UUID departmentId, UUID positionId,
                               String status, Instant createdAt) {

    static EmployeeResponse from(Employee employee) {
        return new EmployeeResponse(employee.id().value(), employee.name(), employee.email().value(),
                employee.departmentId(), employee.positionId(), employee.status().name(), employee.createdAt());
    }
}
