package com.company.hr.employee.application.command;

import java.util.UUID;

public record CreateEmployeeCommand(String name, String email, UUID departmentId, UUID positionId) {
}