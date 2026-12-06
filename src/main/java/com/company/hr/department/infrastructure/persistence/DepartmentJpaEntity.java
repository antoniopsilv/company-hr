package com.company.hr.department.infrastructure.persistence;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** Entidade JPA: separada do agregado {@code Department}; mapeada pelo adapter. */
@Entity
@Table(name = "department")
class DepartmentJpaEntity {

    @Id
    private UUID id;

    @Column(name = "name", nullable = false, length = 120, unique = true)
    private String name;

    @Column(name = "cost_center_code", nullable = false, length = 30)
    private String costCenterCode;

    protected DepartmentJpaEntity() {
    }

    DepartmentJpaEntity(UUID id, String name, String costCenterCode) {
        this.id = id;
        this.name = name;
        this.costCenterCode = costCenterCode;
    }

    UUID getId() { return id; }
    String getName() { return name; }
    String getCostCenterCode() { return costCenterCode; }
}
