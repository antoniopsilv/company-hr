package com.company.hr.department.domain;

import static java.util.Objects.requireNonNull;

import java.util.UUID;

public record DepartmentId(UUID value) {

    public DepartmentId {
        requireNonNull(value, "DepartmentId não pode ser nulo");
    }

    public static DepartmentId generate() {
        return new DepartmentId(UUID.randomUUID());
    }
}
