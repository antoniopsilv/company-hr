package com.company.hr.department.domain;

public interface DepartmentRepository {
    void save(Department department);
    boolean existsByName(String name);
}
