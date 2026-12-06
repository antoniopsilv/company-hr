package com.company.hr.employee.infrastructure.outbox;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.transaction.IllegalTransactionStateException;

import com.company.hr.department.domain.Department;
import com.company.hr.department.domain.DepartmentId;
import com.company.hr.department.domain.DepartmentRepository;
import com.company.hr.employee.application.command.CreateEmployeeCommand;
import com.company.hr.employee.application.usecase.CreateEmployeeUseCase;
import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.position.domain.Position;
import com.company.hr.position.domain.PositionId;
import com.company.hr.position.domain.PositionLevel;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.support.PostgresTestConfig;

/** Integração (PostgreSQL real): sem transação de teste, para que commit e rollback sejam reais. */
@SpringBootTest
@Import(PostgresTestConfig.class)
class EmployeeOutboxPublisherTest {

    @Autowired
    private CreateEmployeeUseCase createEmployee;

    @Autowired
    private EmployeeOutboxPublisher publisher;

    @Autowired
    private DepartmentRepository departments;

    @Autowired
    private PositionRepository positions;

    @Autowired
    private JdbcTemplate jdbc;

    @MockitoSpyBean
    private EmployeeEventSerializer serializer;

    @AfterEach
    void cleanUp() {
        Mockito.reset(serializer);
        jdbc.update("delete from outbox_event");
        jdbc.update("delete from employee");
        jdbc.update("delete from position");
        jdbc.update("delete from department");
    }

    @Test
    @DisplayName("REQ-12: Given colaborador criado, When o caso de uso conclui, Then employee e outbox_event existem, pendente de publicação")
    void gravaOutboxNaMesmaTransacao() {
        // Given
        var command = commandWithExistingDepartmentAndPosition("ana.outbox@example.com");

        // When
        var id = createEmployee.execute(command);

        // Then
        assertThat(count("employee")).isEqualTo(1);
        var row = jdbc.queryForMap(
                "select aggregate_type, aggregate_id, event_type, published_at, payload::text as payload from outbox_event");
        assertThat(row.get("aggregate_type")).isEqualTo("Employee");
        assertThat(row.get("aggregate_id")).isEqualTo(id.value());
        assertThat(row.get("event_type")).isEqualTo("EmployeeCreated");
        assertThat(row.get("published_at")).isNull();
        assertThat((String) row.get("payload")).contains("\"version\": 1");
    }

    @Test
    @DisplayName("AC-05: Given falha ao gravar o outbox no banco, When colaborador é criado, Then ocorre rollback do colaborador")
    void falhaNoOutboxFazRollbackDoColaborador() {
        // Given: mensagem inválida (aggregate_type nulo) é rejeitada pelo NOT NULL do banco
        doReturn(new OutboxMessage(UUID.randomUUID(), null, UUID.randomUUID(), "EmployeeCreated",
                "{}", Instant.now())).when(serializer).serialize(any());
        var command = commandWithExistingDepartmentAndPosition("falha.outbox@example.com");

        // When
        assertThatThrownBy(() -> createEmployee.execute(command)).isInstanceOf(RuntimeException.class);

        // Then
        assertThat(count("employee")).isZero();
        assertThat(count("outbox_event")).isZero();
    }

    @Test
    @DisplayName("REQ-12: Given chamada sem transação ativa, When publica eventos, Then é rejeitada")
    void exigeTransacaoAtiva() {
        var employee = Employee.create(EmployeeId.generate(), "Ana", new Email("a@example.com"),
                UUID.randomUUID(), UUID.randomUUID(), Instant.now());
        var events = employee.pullDomainEvents();

        assertThatThrownBy(() -> publisher.publishAll(List.copyOf(events)))
                .isInstanceOf(IllegalTransactionStateException.class);
    }

    private CreateEmployeeCommand commandWithExistingDepartmentAndPosition(String email) {
        var departmentId = DepartmentId.generate();
        departments.save(Department.create(departmentId, "RH-" + UUID.randomUUID(), "CC-1"));
        var positionId = PositionId.generate();
        positions.save(Position.create(positionId, "Analista", PositionLevel.PLENO));
        return new CreateEmployeeCommand("Ana Souza", email, departmentId.value(), positionId.value());
    }

    private int count(String table) {
        return jdbc.queryForObject("select count(*) from " + table, Integer.class);
    }
}