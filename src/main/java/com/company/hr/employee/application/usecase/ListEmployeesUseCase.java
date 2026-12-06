package com.company.hr.employee.application.usecase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.hr.employee.application.query.ListEmployeesQuery;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.share.domain.PageQuery;
import com.company.hr.share.domain.PageResult;

@Service
public class ListEmployeesUseCase {

    private final EmployeeRepository repository;

    public ListEmployeesUseCase(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public PageResult<Employee> execute(ListEmployeesQuery query) {
        return repository.findAll(new PageQuery(query.page(), query.size()));
    }
}
