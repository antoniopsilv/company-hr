package com.company.hr.employee.domain;


import java.time.Instant;
import java.util.UUID;

import com.company.hr.share.domain.DomainEvent;

public record EmployeeStatusChangedEvent(
        UUID eventId,
        EmployeeId employeeId,
        EmployeeStatus previousStatus,
        EmployeeStatus newStatus,
        Instant occurredAt) implements DomainEvent {

    @Override
    public UUID aggregateId() {
        return employeeId.value();
    }
}