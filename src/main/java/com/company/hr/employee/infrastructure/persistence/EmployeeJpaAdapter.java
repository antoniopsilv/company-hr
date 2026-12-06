package com.company.hr.employee.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.share.domain.PageQuery;
import com.company.hr.share.domain.PageResult;

/** Adapter de saída: implementa a porta de domínio com Spring Data JPA. */
@Repository
public class EmployeeJpaAdapter implements EmployeeRepository {

    private final EmployeeJpaRepository jpa;

    public EmployeeJpaAdapter(EmployeeJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public Employee save(Employee employee) {
        jpa.saveAndFlush(toEntity(employee)); // flush: violação de unicidade aparece já no caso de uso
        return employee;
    }

    @Override
    public Optional<Employee> findById(EmployeeId id) {
        return jpa.findById(id.value()).map(EmployeeJpaAdapter::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpa.existsByEmail(email.value());
    }

    @Override
    public PageResult<Employee> findAll(PageQuery query) {
        var pageable = PageRequest.of(query.page(), query.size(), Sort.by("createdAt", "id"));
        var page = jpa.findAll(pageable);
        List<Employee> content = page.getContent().stream().map(EmployeeJpaAdapter::toDomain).toList();
        return new PageResult<>(content, query.page(), query.size(), page.getTotalElements());
    }

    @Override
    public List<Employee> searchByDepartmentName(String departmentName) {
        return jpa.findByDepartmentName(departmentName).stream().map(EmployeeJpaAdapter::toDomain).toList();
    }

    private static EmployeeJpaEntity toEntity(Employee employee) {
        return new EmployeeJpaEntity(employee.id().value(), employee.name(), employee.email().value(),
                employee.departmentId(), employee.positionId(), employee.status(), employee.createdAt());
    }

    private static Employee toDomain(EmployeeJpaEntity entity) {
        return Employee.reconstitute(new EmployeeId(entity.getId()), entity.getName(),
                new Email(entity.getEmail()), entity.getDepartmentId(), entity.getPositionId(),
                entity.getStatus(), entity.getCreatedAt());
    }
}
