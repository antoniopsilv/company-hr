package com.company.hr.department.domain;

import java.util.Optional;

public interface DepartmentRepository {
    void save(Department department);
    Optional<Department> findById(DepartmentId id);
    boolean existsByName(String name);
    /** Resolve departamento pelo nome (único no schema); usado para criar colaborador por nome (REQ-16). */
    Optional<Department> findByName(String name);
}
