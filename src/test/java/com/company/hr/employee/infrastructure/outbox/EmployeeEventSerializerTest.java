package com.company.hr.employee.infrastructure.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.share.domain.DomainEvent;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

class EmployeeEventSerializerTest {

    private static final Instant NOW = Instant.parse("2026-01-10T12:00:00Z");

    private final ObjectMapper json = new ObjectMapper();
    private final EmployeeEventSerializer serializer = new EmployeeEventSerializer(json);

    @Test
    @DisplayName("REQ-12: Given EmployeeCreatedEvent, When serializado, Then envelope v1 traz eventId, tipo, data e aggregateId")
    void serializaEventoDeCriacao() throws Exception {
        // Given
        var departmentId = UUID.randomUUID();
        var positionId = UUID.randomUUID();
        var employee = Employee.create(EmployeeId.generate(), "Ana Souza",
                new Email("Ana@Example.com"), departmentId, positionId, NOW);
        var event = employee.pullDomainEvents().get(0);

        // When
        var message = serializer.serialize(event);
        JsonNode payload = json.readTree(message.payload());

        // Then
        assertThat(message.id()).isEqualTo(event.eventId());
        assertThat(message.aggregateType()).isEqualTo("Employee");
        assertThat(message.aggregateId()).isEqualTo(event.aggregateId());
        assertThat(message.eventType()).isEqualTo("EmployeeCreated");
        assertThat(message.createdAt()).isEqualTo(NOW);
        assertThat(payload.get("eventId").asText()).isEqualTo(event.eventId().toString());
        assertThat(payload.get("eventType").asText()).isEqualTo("EmployeeCreated");
        assertThat(payload.get("version").asInt()).isEqualTo(1);
        assertThat(payload.get("occurredAt").asText()).isEqualTo("2026-01-10T12:00:00Z");
        assertThat(payload.get("aggregateId").asText()).isEqualTo(event.aggregateId().toString());
        var data = payload.get("data");
        assertThat(data.get("name").asText()).isEqualTo("Ana Souza");
        assertThat(data.get("email").asText()).isEqualTo("ana@example.com");
        assertThat(data.get("departmentId").asText()).isEqualTo(departmentId.toString());
        assertThat(data.get("positionId").asText()).isEqualTo(positionId.toString());
    }

    @Test
    @DisplayName("REQ-11/REQ-12: Given EmployeeStatusChangedEvent, When serializado, Then data traz previous e current")
    void serializaEventoDeMudancaDeStatus() throws Exception {
        // Given
        var employee = Employee.create(EmployeeId.generate(), "Ana Souza",
                new Email("ana@example.com"), UUID.randomUUID(), UUID.randomUUID(), NOW);
        employee.pullDomainEvents();
        employee.inactivate(NOW.plusSeconds(60));
        var event = employee.pullDomainEvents().get(0);

        // When
        var message = serializer.serialize(event);
        JsonNode payload = json.readTree(message.payload());

        // Then
        assertThat(message.eventType()).isEqualTo("EmployeeStatusChanged");
        assertThat(payload.get("version").asInt()).isEqualTo(1);
        assertThat(payload.get("data").get("previous").asText()).isEqualTo("ACTIVE");
        assertThat(payload.get("data").get("current").asText()).isEqualTo("INACTIVE");
    }

    @Test
    @DisplayName("REQ-12: Given evento desconhecido, When serializado, Then é rejeitado (nunca grava envelope incorreto)")
    void eventoDesconhecidoEhRejeitado() {
        DomainEvent unknown = new DomainEvent() {
            @Override public UUID eventId() { return UUID.randomUUID(); }
            @Override public UUID aggregateId() { return UUID.randomUUID(); }
            @Override public Instant occurredAt() { return NOW; }
        };

        assertThatThrownBy(() -> serializer.serialize(unknown))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
