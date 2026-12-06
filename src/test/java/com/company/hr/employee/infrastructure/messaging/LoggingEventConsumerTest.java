package com.company.hr.employee.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import com.fasterxml.jackson.databind.ObjectMapper;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

class LoggingEventConsumerTest {

    private final LoggingEventConsumer consumer = new LoggingEventConsumer(new EventEnvelopeParser(new ObjectMapper()));

    private ListAppender<ILoggingEvent> appender;
    private Logger logger;

    @BeforeEach
    void attachAppender() {
        logger = (Logger) LoggerFactory.getLogger(LoggingEventConsumer.class);
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
    }

    @AfterEach
    void detachAppender() {
        logger.detachAppender(appender);
    }

    @Test
    @DisplayName("REQ-14: Given evento do tópico, When consumido, Then loga eventId, eventType, aggregateId, version e occurredAt")
    void logsStructuredEvent() {
        // Given
        var eventId = UUID.randomUUID();
        var aggregateId = UUID.randomUUID();

        // When
        consumer.onMessage(envelope(eventId, aggregateId));

        // Then
        assertThat(messages()).singleElement().satisfies(message -> {
            assertThat(message).contains("eventId=" + eventId);
            assertThat(message).contains("aggregateId=" + aggregateId);
            assertThat(message).contains("eventType=EmployeeCreated");
            assertThat(message).contains("version=1");
            assertThat(message).contains("occurredAt=2026-01-10T12:00:00Z");
        });
    }

    @Test
    @DisplayName("REQ-14: Given evento com dados pessoais, When consumido, Then o log não contém e-mail nem nome (sem PII)")
    void doesNotLogPersonalData() {
        consumer.onMessage(envelope(UUID.randomUUID(), UUID.randomUUID()));

        assertThat(messages()).singleElement().satisfies(message -> {
            assertThat(message).doesNotContain("ana.souza@example.com");
            assertThat(message).doesNotContain("Ana Souza");
        });
    }

    @Test
    @DisplayName("REQ-14: Given mensagem malformada, When consumida, Then falha (política de erro do Kafka decide o descarte)")
    void malformedMessageFails() {
        assertThatThrownBy(() -> consumer.onMessage("isto não é json"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private List<String> messages() {
        return appender.list.stream().map(ILoggingEvent::getFormattedMessage).toList();
    }

    private static String envelope(UUID eventId, UUID aggregateId) {
        return "{\"eventId\":\"" + eventId + "\",\"eventType\":\"EmployeeCreated\",\"version\":1,"
                + "\"occurredAt\":\"2026-01-10T12:00:00Z\",\"aggregateId\":\"" + aggregateId + "\","
                + "\"data\":{\"name\":\"Ana Souza\",\"email\":\"ana.souza@example.com\"}}";
    }
}
