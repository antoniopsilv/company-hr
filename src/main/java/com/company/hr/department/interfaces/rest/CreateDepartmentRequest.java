package com.company.hr.department.interfaces.rest;

import jakarta.validation.constraints.NotBlank;

public record CreateDepartmentRequest(@NotBlank String name, @NotBlank String costCenterCode) {
}
