package com.company.hr.employee.application.command;

import java.util.UUID;

public record InactivateEmployeeCommand(UUID employeeId) {}