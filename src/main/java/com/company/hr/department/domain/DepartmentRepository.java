package com.company.hr.department.domain;

import java.util.Optional;

public interface DepartmentRepository {
    void save(Department department);
    Optional<Department> findById(DepartmentId id);
    boolean existsByName(String name);
}
