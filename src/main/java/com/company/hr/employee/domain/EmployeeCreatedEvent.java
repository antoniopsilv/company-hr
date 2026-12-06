package com.company.hr.employee.domain;

import java.time.Instant;
import java.util.UUID;

import com.company.hr.share.domain.DomainEvent;

public record EmployeeCreatedEvent(
        UUID eventId,
        EmployeeId employeeId,
        String name,
        Email email,
        UUID departmentId,
        UUID positionId,
        Instant occurredAt) implements DomainEvent {

    @Override
    public UUID aggregateId() {
        return employeeId.value();
    }
}