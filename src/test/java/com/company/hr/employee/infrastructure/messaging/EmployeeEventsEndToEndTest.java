package com.company.hr.employee.infrastructure.messaging;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.kafka.KafkaContainer;

import com.company.hr.department.domain.Department;
import com.company.hr.department.domain.DepartmentId;
import com.company.hr.department.domain.DepartmentRepository;
import com.company.hr.employee.application.command.CreateEmployeeCommand;
import com.company.hr.employee.application.usecase.CreateEmployeeUseCase;
import com.company.hr.position.domain.Position;
import com.company.hr.position.domain.PositionId;
import com.company.hr.position.domain.PositionLevel;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.support.PostgresTestConfig;

/**
 * E2E com PostgreSQL e Kafka reais: caso de uso -> outbox -> relay -> Kafka -> consumidor -> employee_events.
 */
@SpringBootTest(properties = {
        "hr.outbox.relay.enabled=true",
        "hr.outbox.poll-interval=300",
        "hr.consumers.enabled=true"
})
@Import(PostgresTestConfig.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS) // para agendador e listeners ao fim da classe
class EmployeeEventsEndToEndTest {

    private static final String TOPIC = "hr.employee.v1";

    private static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:3.8.0");

    static {
        KAFKA.start();
    }

    @DynamicPropertySource
    static void kafkaProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
    }

    @Autowired
    private CreateEmployeeUseCase createEmployee;

    @Autowired
    private DepartmentRepository departments;

    @Autowired
    private PositionRepository positions;

    @Autowired
    private KafkaTemplate<String, String> kafka;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void cleanUp() {
        jdbc.update("delete from employee_events");
        jdbc.update("delete from outbox_event");
        jdbc.update("delete from employee");
        jdbc.update("delete from position");
        jdbc.update("delete from department");
    }

    @Test
    @DisplayName("REQ-15: Given colaborador criado, When o relay publica, Then o consumidor grava uma linha em employee_events")
    void createdEmployeeReachesEventHistory() {
        // Given
        var departmentId = DepartmentId.generate();
        departments.save(Department.create(departmentId, "RH-" + UUID.randomUUID(), "CC-1"));
        var positionId = PositionId.generate();
        positions.save(Position.create(positionId, "Analista", PositionLevel.PLENO));

        // When
        var id = createEmployee.execute(new CreateEmployeeCommand(
                "Ana Souza", "e2e@example.com", departmentId.value(), positionId.value()));

        // Then
        await().atMost(Duration.ofSeconds(60)).untilAsserted(() ->
                assertThat(rowsFor(id.value())).isEqualTo(1));
        var row = jdbc.queryForMap("select event_type, payload::text as payload from employee_events where employee_id = ?",
                id.value());
        assertThat(row.get("event_type")).isEqualTo("EmployeeCreated");
        assertThat((String) row.get("payload")).contains("\"version\": 1");
    }

    @Test
    @DisplayName("AC-06: Given o mesmo evento publicado duas vezes no tópico, When consumido, Then employee_events tem uma linha só")
    void redeliveredEventIsStoredOnce() throws Exception {
        // Given
        var aggregateId = UUID.randomUUID();
        var duplicated = UUID.randomUUID();
        var sentinel = UUID.randomUUID();

        // When: duplicata seguida de um evento sentinela (mesma key => mesma partição => ordem preservada)
        kafka.send(TOPIC, aggregateId.toString(), envelope(duplicated, aggregateId)).get();
        kafka.send(TOPIC, aggregateId.toString(), envelope(duplicated, aggregateId)).get();
        kafka.send(TOPIC, aggregateId.toString(), envelope(sentinel, aggregateId)).get();

        // Then: quando a sentinela chega, a duplicata já foi processada duas vezes
        await().atMost(Duration.ofSeconds(60)).untilAsserted(() ->
                assertThat(jdbc.queryForObject("select count(*) from employee_events where id = ?",
                        Integer.class, sentinel)).isEqualTo(1));
        assertThat(jdbc.queryForObject("select count(*) from employee_events where id = ?",
                Integer.class, duplicated)).isEqualTo(1);
        assertThat(rowsFor(aggregateId)).isEqualTo(2);
    }

    private int rowsFor(UUID employeeId) {
        return jdbc.queryForObject("select count(*) from employee_events where employee_id = ?",
                Integer.class, employeeId);
    }

    private static String envelope(UUID eventId, UUID aggregateId) {
        return "{\"eventId\":\"" + eventId + "\",\"eventType\":\"EmployeeCreated\",\"version\":1,"
                + "\"occurredAt\":\"2026-01-10T12:00:00Z\",\"aggregateId\":\"" + aggregateId + "\",\"data\":{}}";
    }
}
