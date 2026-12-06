package com.company.hr.employee.infrastructure.outbox;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Component;

import com.company.hr.employee.domain.EmployeeCreatedEvent;
import com.company.hr.employee.domain.EmployeeStatusChangedEvent;
import com.company.hr.share.domain.DomainEvent;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Converte eventos de domínio no envelope JSON v1 (docs/spec.md). Jackson só na infraestrutura. */
@Component
public class EmployeeEventSerializer {

    static final String AGGREGATE_TYPE = "Employee";
    private static final int VERSION = 1;

    private final ObjectMapper json;

    public EmployeeEventSerializer(ObjectMapper json) {
        this.json = json;
    }

    public OutboxMessage serialize(DomainEvent event) {
        return switch (event) {
            case EmployeeCreatedEvent e -> message(e, "EmployeeCreated", createdData(e));
            case EmployeeStatusChangedEvent e -> message(e, "EmployeeStatusChanged", statusData(e));
            default -> throw new IllegalArgumentException(
                    "Evento sem mapeamento de outbox: " + event.getClass().getSimpleName());
        };
    }

    private OutboxMessage message(DomainEvent event, String eventType, Map<String, Object> data) {
        var envelope = new LinkedHashMap<String, Object>();
        envelope.put("eventId", event.eventId().toString());
        envelope.put("eventType", eventType);
        envelope.put("version", VERSION);
        envelope.put("occurredAt", event.occurredAt().toString());
        envelope.put("aggregateId", event.aggregateId().toString());
        envelope.put("data", data);
        try {
            return new OutboxMessage(event.eventId(), AGGREGATE_TYPE, event.aggregateId(), eventType,
                    json.writeValueAsString(envelope), event.occurredAt());
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Falha ao serializar evento " + event.eventId(), ex);
        }
    }

    private static Map<String, Object> createdData(EmployeeCreatedEvent e) {
        var data = new LinkedHashMap<String, Object>();
        data.put("name", e.name());
        data.put("email", e.email().value());
        data.put("departmentId", e.departmentId().toString());
        data.put("positionId", e.positionId().toString());
        return data;
    }

    private static Map<String, Object> statusData(EmployeeStatusChangedEvent e) {
        var data = new LinkedHashMap<String, Object>();
        data.put("previous", e.previousStatus().name());
        data.put("current", e.newStatus().name());
        return data;
    }
}
