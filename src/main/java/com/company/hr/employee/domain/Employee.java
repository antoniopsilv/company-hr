package com.company.hr.employee.domain;

import static java.util.Objects.requireNonNull;

import java.time.Instant;
import java.util.UUID;

import com.company.hr.share.domain.AggregateRoot;
import com.company.hr.share.domain.DomainException;

public class Employee extends AggregateRoot {

    private static final int NAME_MAX_LENGTH = 150; // mesmo limite da coluna

    private final EmployeeId id;
    private final String name;
    private final Email email;
    private final UUID departmentId;
    private final UUID positionId;
    private EmployeeStatus status;
    private final Instant createdAt;

    private Employee(EmployeeId id, String name, Email email, UUID departmentId,
                     UUID positionId, EmployeeStatus status, Instant createdAt) {
        this.id = requireNonNull(id, "id é obrigatório");
        this.name = validName(name);
        this.email = requireNonNull(email, "email é obrigatório");
        this.departmentId = requireNonNull(departmentId, "departmentId é obrigatório");
        this.positionId = requireNonNull(positionId, "positionId é obrigatório");
        this.status = requireNonNull(status, "status é obrigatório");
        this.createdAt = requireNonNull(createdAt, "createdAt é obrigatório");
    }

    /** Criação de um colaborador novo: nasce ATIVO e registra EmployeeCreatedEvent. */
    public static Employee create(EmployeeId id, String name, Email email,
                                  UUID departmentId, UUID positionId, Instant now) {
        var employee = new Employee(id, name, email, departmentId, positionId,
                EmployeeStatus.ACTIVE, now);
        employee.registerEvent(new EmployeeCreatedEvent(
                UUID.randomUUID(), id, employee.name, email, departmentId, positionId, now));
        return employee;
    }

    /** Reconstrução a partir da persistência: não é um fato novo, então não gera evento. */
    public static Employee reconstitute(EmployeeId id, String name, Email email,
                                        UUID departmentId, UUID positionId,
                                        EmployeeStatus status, Instant createdAt) {
        return new Employee(id, name, email, departmentId, positionId, status, createdAt);
    }

    public void inactivate(Instant now) {
        changeStatusTo(EmployeeStatus.INACTIVE, now);
    }

    public void activate(Instant now) {
        changeStatusTo(EmployeeStatus.ACTIVE, now);
    }

    private void changeStatusTo(EmployeeStatus target, Instant now) {
        requireNonNull(now, "now é obrigatório");
        if (status == target) {
            return; // idempotente: sem mudança, sem evento
        }
        var previous = status;
        status = target;
        registerEvent(new EmployeeStatusChangedEvent(UUID.randomUUID(), id, previous, target, now));
    }

    private static String validName(String name) {
        if (name == null || name.isBlank()) {
            throw new DomainException("Nome é obrigatório");
        }
        var trimmed = name.trim();
        if (trimmed.length() > NAME_MAX_LENGTH) {
            throw new DomainException("Nome excede " + NAME_MAX_LENGTH + " caracteres");
        }
        return trimmed;
    }

    public EmployeeId id() { return id; }
    public String name() { return name; }
    public Email email() { return email; }
    public UUID departmentId() { return departmentId; }
    public UUID positionId() { return positionId; }
    public EmployeeStatus status() { return status; }
    public Instant createdAt() { return createdAt; }
}