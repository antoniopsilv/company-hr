package com.company.hr.employee.application.usecase;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.hr.department.domain.DepartmentRepository;
import com.company.hr.employee.application.query.EmployeeView;
import com.company.hr.employee.application.query.SearchEmployeesQuery;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.share.application.ApplicationException;

@Service
public class SearchEmployeesUseCase {

    public static final String DEPARTMENT_REQUIRED = "DEPARTMENT_FILTER_REQUIRED";

    private final EmployeeRepository repository;
    private final DepartmentRepository departments;
    private final PositionRepository positions;

    public SearchEmployeesUseCase(EmployeeRepository repository, DepartmentRepository departments,
                                  PositionRepository positions) {
        this.repository = repository;
        this.departments = departments;
        this.positions = positions;
    }

    @Transactional(readOnly = true)
    public List<EmployeeView> execute(SearchEmployeesQuery query) {
        if (query.department() == null || query.department().isBlank()) {
            throw new ApplicationException(DEPARTMENT_REQUIRED, "Parâmetro 'department' é obrigatório");
        }
        var found = repository.searchByDepartmentName(query.department().trim());
        return EmployeeViewMapper.toViews(found, departments, positions);
    }
}
