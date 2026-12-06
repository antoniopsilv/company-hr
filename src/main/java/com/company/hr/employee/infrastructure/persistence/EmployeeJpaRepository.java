package com.company.hr.employee.infrastructure.persistence;

import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeJpaRepository extends JpaRepository<EmployeeJpaEntity, UUID> {

    boolean existsByEmail(String email);

    @Query("select e from EmployeeJpaEntity e, DepartmentJpaEntity d "
            + "where d.id = e.departmentId and d.name = :name "
            + "order by e.createdAt, e.id")
    List<EmployeeJpaEntity> findByDepartmentName(@Param("name") String name);
}
