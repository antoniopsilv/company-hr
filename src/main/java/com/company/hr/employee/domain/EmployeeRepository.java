package com.company.hr.employee.domain;

import java.util.Optional;

public interface EmployeeRepository {
    Employee save(Employee employee);
    Optional<Employee> findById(EmployeeId id);
    boolean existsByEmail(Email email);
}