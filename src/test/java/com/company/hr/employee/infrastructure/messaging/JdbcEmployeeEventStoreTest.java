package com.company.hr.employee.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import com.company.hr.employee.application.command.RecordEmployeeEventCommand;
import com.company.hr.support.PostgresTestConfig;

@JdbcTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({PostgresTestConfig.class, JdbcEmployeeEventStore.class})
class JdbcEmployeeEventStoreTest {

    private static final Instant OCCURRED = Instant.parse("2026-01-10T12:00:00Z");

    @Autowired
    private JdbcEmployeeEventStore store;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    @DisplayName("REQ-15: Given evento novo, When salvo, Then grava id, colaborador, tipo, payload JSONB e data do evento")
    void savesNewEvent() {
        // Given
        var event = event(UUID.randomUUID(), UUID.randomUUID());

        // When
        boolean saved = store.saveIfAbsent(event);

        // Then
        assertThat(saved).isTrue();
        var row = jdbc.queryForMap("select employee_id, event_type, payload::text as payload, occurred_at "
                + "from employee_events where id = ?", event.eventId());
        assertThat(row.get("employee_id")).isEqualTo(event.employeeId());
        assertThat(row.get("event_type")).isEqualTo("EmployeeCreated");
        assertThat((String) row.get("payload")).contains("\"eventType\": \"EmployeeCreated\"");
        assertThat(((java.sql.Timestamp) row.get("occurred_at")).toInstant()).isEqualTo(OCCURRED);
    }

    @Test
    @DisplayName("AC-06: Given mesmo eventId entregue duas vezes, When salvo de novo, Then continua 1 linha e devolve false")
    void sameEventIdTwiceKeepsSingleRow() {
        // Given
        var event = event(UUID.randomUUID(), UUID.randomUUID());
        store.saveIfAbsent(event);

        // When
        boolean second = store.saveIfAbsent(event);

        // Then
        assertThat(second).isFalse();
        assertThat(count(event.eventId())).isEqualTo(1);
    }

    @Test
    @DisplayName("REQ-15: Given dois eventIds diferentes, When salvos, Then ficam duas linhas")
    void differentEventIdsAreBothSaved() {
        var employeeId = UUID.randomUUID();
        var first = event(UUID.randomUUID(), employeeId);
        var second = event(UUID.randomUUID(), employeeId);

        store.saveIfAbsent(first);
        store.saveIfAbsent(second);

        assertThat(jdbc.queryForObject("select count(*) from employee_events where employee_id = ?",
                Integer.class, employeeId)).isEqualTo(2);
    }

    private int count(UUID eventId) {
        return jdbc.queryForObject("select count(*) from employee_events where id = ?", Integer.class, eventId);
    }

    private static RecordEmployeeEventCommand event(UUID eventId, UUID employeeId) {
        return new RecordEmployeeEventCommand(eventId, employeeId, "EmployeeCreated",
                "{\"eventType\":\"EmployeeCreated\"}", OCCURRED);
    }
}
