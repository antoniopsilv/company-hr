package com.company.hr.employee.infrastructure.messaging;

import java.sql.Timestamp;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.company.hr.employee.application.command.RecordEmployeeEventCommand;
import com.company.hr.employee.application.port.EmployeeEventStore;

/** Idempotência por {@code id = eventId}: {@code ON CONFLICT DO NOTHING} (AC-06). */
@Repository
class JdbcEmployeeEventStore implements EmployeeEventStore {

    private final JdbcTemplate jdbc;

    JdbcEmployeeEventStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public boolean saveIfAbsent(RecordEmployeeEventCommand event) {
        int inserted = jdbc.update("""
                insert into employee_events (id, employee_id, event_type, payload, occurred_at)
                values (?, ?, ?, ?::jsonb, ?)
                on conflict (id) do nothing
                """,
                event.eventId(), event.employeeId(), event.eventType(), event.payload(),
                Timestamp.from(event.occurredAt()));
        return inserted == 1;
    }
}
