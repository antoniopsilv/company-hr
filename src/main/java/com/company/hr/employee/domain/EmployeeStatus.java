package com.company.hr.employee.domain;

public enum EmployeeStatus {
    ACTIVE,
    INACTIVE;

    public boolean isActive() {
        return this == ACTIVE;
    }
}