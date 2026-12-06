package com.company.hr.employee.domain;

import java.util.List;
import java.util.Optional;

import com.company.hr.share.domain.PageQuery;
import com.company.hr.share.domain.PageResult;

public interface EmployeeRepository {
    Employee save(Employee employee);
    Optional<Employee> findById(EmployeeId id);
    boolean existsByEmail(Email email);
    /** Lista paginada ordenada por createdAt e id (REQ-04). */
    PageResult<Employee> findAll(PageQuery query);
    /** Colaboradores cujo departamento tem o nome informado; vazio se não houver (REQ-05, AC-04). */
    List<Employee> searchByDepartmentName(String departmentName);
}