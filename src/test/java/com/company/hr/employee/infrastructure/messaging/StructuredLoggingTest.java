package com.company.hr.employee.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.context.annotation.Import;

import com.company.hr.support.PostgresTestConfig;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/** NFR-01: smoke do log estruturado. Sobe o contexto real (formato de log vem do application.yml). */
@SpringBootTest
@Import(PostgresTestConfig.class)
@ExtendWith(OutputCaptureExtension.class)
class StructuredLoggingTest {

    @Autowired
    private ObjectMapper json;

    @Test
    @DisplayName("NFR-01: Given evento consumido, When o consumidor loga, Then a linha é JSON com eventId e aggregateId como campos e sem dados pessoais")
    void eventLogIsJsonWithEventIdField(CapturedOutput output) throws Exception {
        // Given
        var eventId = UUID.randomUUID();
        var aggregateId = UUID.randomUUID();
        var consumer = new LoggingEventConsumer(new EventEnvelopeParser(json));

        // When
        consumer.onMessage("{\"eventId\":\"" + eventId + "\",\"eventType\":\"EmployeeCreated\",\"version\":1,"
                + "\"occurredAt\":\"2026-01-10T12:00:00Z\",\"aggregateId\":\"" + aggregateId + "\","
                + "\"data\":{\"email\":\"pessoa.privada@example.com\"}}");

        // Then
        var line = output.getAll().lines()
                .filter(l -> l.startsWith("{") && l.contains(eventId.toString()))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Nenhuma linha JSON com o eventId. Saída:\n" + output.getAll()));
        JsonNode log = json.readTree(line);
        assertThat(log.get("message").asText()).contains("Evento recebido");
        assertThat(log.get("eventId").asText()).isEqualTo(eventId.toString());
        assertThat(log.get("aggregateId").asText()).isEqualTo(aggregateId.toString());
        assertThat(output.getAll()).doesNotContain("pessoa.privada@example.com");
    }
}
