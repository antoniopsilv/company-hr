package com.company.hr.employee.application.usecase;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.share.domain.PageQuery;
import com.company.hr.share.domain.PageResult;

/** Fake em memória (sem Mockito, conforme a skill test-strategy). */
final class InMemoryEmployeeRepository implements EmployeeRepository {

    final List<Employee> items = new ArrayList<>();
    final Map<UUID, String> departmentNames = new HashMap<>();
    int saveCount;

    @Override
    public Employee save(Employee employee) {
        saveCount++;
        items.removeIf(e -> e.id().equals(employee.id()));
        items.add(employee);
        return employee;
    }

    @Override
    public Optional<Employee> findById(EmployeeId id) {
        return items.stream().filter(e -> e.id().equals(id)).findFirst();
    }

    @Override
    public boolean existsByEmail(Email email) {
        return items.stream().anyMatch(e -> e.email().equals(email));
    }

    @Override
    public PageResult<Employee> findAll(PageQuery query) {
        var sorted = items.stream().sorted(Comparator.comparing(Employee::createdAt)).toList();
        int from = Math.min(query.page() * query.size(), sorted.size());
        int to = Math.min(from + query.size(), sorted.size());
        return new PageResult<>(sorted.subList(from, to), query.page(), query.size(), sorted.size());
    }

    @Override
    public List<Employee> searchByDepartmentName(String departmentName) {
        return items.stream()
                .filter(e -> departmentName.equals(departmentNames.get(e.departmentId())))
                .toList();
    }
}
