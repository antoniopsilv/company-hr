package com.company.hr.employee.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.company.hr.employee.application.command.InactivateEmployeeCommand;
import com.company.hr.employee.application.exception.EmployeeNotFoundException;
import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.employee.domain.EmployeeStatus;
import com.company.hr.employee.domain.EmployeeStatusChangedEvent;
import com.company.hr.share.application.DomainEventPublisher;
import com.company.hr.share.domain.DomainEvent;

class InactivateEmployeeUseCaseTest {

    private static final Instant CREATED = Instant.parse("2026-01-10T12:00:00Z");
    private static final Instant NOW = Instant.parse("2026-02-01T09:30:00Z");

    private InMemoryEmployeeRepository repository;
    private List<DomainEvent> published;
    private InactivateEmployeeUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryEmployeeRepository();
        published = new ArrayList<>();
        DomainEventPublisher publisher = published::addAll;
        useCase = new InactivateEmployeeUseCase(repository, publisher, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("AC-03: Given id inexistente, When inativa, Then NotFound sem salvar nem publicar")
    void unknownIdIsNotFound() {
        var command = new InactivateEmployeeCommand(UUID.randomUUID());

        assertThatThrownBy(() -> useCase.execute(command)).isInstanceOf(EmployeeNotFoundException.class);
        assertThat(repository.saveCount).isZero();
        assertThat(published).isEmpty();
    }

    @Test
    @DisplayName("REQ-06/REQ-11: Given colaborador ativo, When inativa, Then fica INACTIVE e publica EmployeeStatusChangedEvent")
    void activeBecomesInactiveAndPublishesEvent() {
        // Given
        var employee = activeEmployee();

        // When
        useCase.execute(new InactivateEmployeeCommand(employee.id().value()));

        // Then
        assertThat(repository.findById(employee.id()).orElseThrow().status()).isEqualTo(EmployeeStatus.INACTIVE);
        assertThat(published).singleElement().isInstanceOfSatisfying(EmployeeStatusChangedEvent.class, event -> {
            assertThat(event.previousStatus()).isEqualTo(EmployeeStatus.ACTIVE);
            assertThat(event.newStatus()).isEqualTo(EmployeeStatus.INACTIVE);
            assertThat(event.occurredAt()).isEqualTo(NOW);
        });
    }

    @Test
    @DisplayName("AC-03: Given colaborador já inativo, When inativa de novo, Then conclui sem novo evento")
    void alreadyInactiveIsIdempotent() {
        // Given
        var employee = activeEmployee();
        var command = new InactivateEmployeeCommand(employee.id().value());
        useCase.execute(command);
        published.clear();

        // When
        useCase.execute(command);

        // Then
        assertThat(published).isEmpty();
        assertThat(repository.findById(employee.id()).orElseThrow().status()).isEqualTo(EmployeeStatus.INACTIVE);
    }

    private Employee activeEmployee() {
        var employee = Employee.reconstitute(EmployeeId.generate(), "Ana Souza", new Email("ana@example.com"),
                UUID.randomUUID(), UUID.randomUUID(), EmployeeStatus.ACTIVE, CREATED);
        repository.save(employee);
        repository.saveCount = 0;
        return employee;
    }
}
