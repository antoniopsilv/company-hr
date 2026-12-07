package com.company.hr.employee.application.usecase;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.hr.department.domain.DepartmentRepository;
import com.company.hr.employee.application.query.EmployeeView;
import com.company.hr.employee.application.query.ListEmployeesQuery;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.share.domain.PageQuery;
import com.company.hr.share.domain.PageResult;

@Service
public class ListEmployeesUseCase {

    private final EmployeeRepository repository;
    private final DepartmentRepository departments;
    private final PositionRepository positions;

    public ListEmployeesUseCase(EmployeeRepository repository, DepartmentRepository departments,
                                PositionRepository positions) {
        this.repository = repository;
        this.departments = departments;
        this.positions = positions;
    }

    @Transactional(readOnly = true)
    public PageResult<EmployeeView> execute(ListEmployeesQuery query) {
        var page = repository.findAll(new PageQuery(query.page(), query.size()));
        var views = EmployeeViewMapper.toViews(page.content(), departments, positions);
        return new PageResult<>(views, page.page(), page.size(), page.totalElements());
    }
}
