package com.company.hr.employee.infrastructure.persistence;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import com.company.hr.employee.domain.EmployeeStatus;

/** Entidade JPA: separada do agregado {@code Employee}; mapeada pelo adapter. */
@Entity
@Table(name = "employee")
class EmployeeJpaEntity {

    @Id
    private UUID id;

    @Column(name = "name", nullable = false, length = 150)
    private String name;

    @Column(name = "email", nullable = false, length = 180, unique = true)
    private String email;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "position_id", nullable = false)
    private UUID positionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private EmployeeStatus status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected EmployeeJpaEntity() {
    }

    EmployeeJpaEntity(UUID id, String name, String email, UUID departmentId, UUID positionId,
                      EmployeeStatus status, Instant createdAt) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.departmentId = departmentId;
        this.positionId = positionId;
        this.status = status;
        this.createdAt = createdAt;
    }

    UUID getId() { return id; }
    String getName() { return name; }
    String getEmail() { return email; }
    UUID getDepartmentId() { return departmentId; }
    UUID getPositionId() { return positionId; }
    EmployeeStatus getStatus() { return status; }
    Instant getCreatedAt() { return createdAt; }
}
