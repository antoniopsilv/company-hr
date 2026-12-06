package com.company.hr.employee.infrastructure.messaging;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/** Lê o cabeçalho do envelope JSON v1. Mensagem inválida gera {@link IllegalArgumentException}. */
@Component
class EventEnvelopeParser {

    private final ObjectMapper json;

    EventEnvelopeParser(ObjectMapper json) {
        this.json = json;
    }

    EventEnvelope parse(String payload) {
        try {
            JsonNode root = json.readTree(payload);
            return new EventEnvelope(
                    UUID.fromString(required(root, "eventId")),
                    required(root, "eventType"),
                    Integer.parseInt(required(root, "version")),
                    Instant.parse(required(root, "occurredAt")),
                    UUID.fromString(required(root, "aggregateId")));
        } catch (Exception ex) {
            throw new IllegalArgumentException("Envelope de evento inválido", ex);
        }
    }

    private static String required(JsonNode root, String field) {
        var node = root.get(field);
        if (node == null || node.isNull()) {
            throw new IllegalArgumentException("Campo ausente: " + field);
        }
        return node.asText();
    }
}
