package com.company.hr.department.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import com.company.hr.department.domain.Department;
import com.company.hr.department.domain.DepartmentId;
import com.company.hr.department.domain.DepartmentRepository;

/** Adapter de saída: implementa a porta de domínio com Spring Data JPA. */
@Repository
public class DepartmentJpaAdapter implements DepartmentRepository {

    private final DepartmentJpaRepository jpa;

    public DepartmentJpaAdapter(DepartmentJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public void save(Department department) {
        jpa.saveAndFlush(toEntity(department)); // flush: violação de unicidade aparece já no caso de uso
    }

    @Override
    public Optional<Department> findById(DepartmentId id) {
        return jpa.findById(id.value()).map(DepartmentJpaAdapter::toDomain);
    }

    @Override
    public boolean existsByName(String name) {
        return jpa.existsByName(name);
    }

    @Override
    public Optional<Department> findByName(String name) {
        return jpa.findByName(name).map(DepartmentJpaAdapter::toDomain);
    }

    @Override
    public List<Department> findByIds(List<DepartmentId> ids) {
        var rawIds = ids.stream().map(DepartmentId::value).toList();
        return jpa.findAllById(rawIds).stream().map(DepartmentJpaAdapter::toDomain).toList();
    }

    private static DepartmentJpaEntity toEntity(Department department) {
        return new DepartmentJpaEntity(department.id().value(), department.name(), department.costCenterCode());
    }

    private static Department toDomain(DepartmentJpaEntity entity) {
        return Department.create(new DepartmentId(entity.getId()), entity.getName(), entity.getCostCenterCode());
    }
}
