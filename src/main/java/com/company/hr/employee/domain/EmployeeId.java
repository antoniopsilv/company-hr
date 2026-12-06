package com.company.hr.employee.domain;

import java.util.UUID;
import static java.util.Objects.requireNonNull;

public record EmployeeId(UUID value) {

    public EmployeeId {
        requireNonNull(value, "EmployeeId não pode ser nulo");
    }

    public static EmployeeId generate() {
        return new EmployeeId(UUID.randomUUID());
    }

    public static EmployeeId from(String value) {
        return new EmployeeId(UUID.fromString(value));
    }
}

