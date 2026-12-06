package com.company.hr.employee.application.usecase;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.hr.employee.application.query.SearchEmployeesQuery;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.share.application.ApplicationException;

@Service
public class SearchEmployeesUseCase {

    public static final String DEPARTMENT_REQUIRED = "DEPARTMENT_FILTER_REQUIRED";

    private final EmployeeRepository repository;

    public SearchEmployeesUseCase(EmployeeRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<Employee> execute(SearchEmployeesQuery query) {
        if (query.department() == null || query.department().isBlank()) {
            throw new ApplicationException(DEPARTMENT_REQUIRED, "Parâmetro 'department' é obrigatório");
        }
        return repository.searchByDepartmentName(query.department().trim());
    }
}
