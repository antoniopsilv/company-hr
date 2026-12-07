package com.company.hr.department.infrastructure.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentJpaRepository extends JpaRepository<DepartmentJpaEntity, UUID> {
    boolean existsByName(String name);
    Optional<DepartmentJpaEntity> findByName(String name);
}
