package com.company.hr.employee.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.company.hr.employee.application.command.CreateEmployeeCommand;
import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.EmailAlreadyInUseException;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeCreatedEvent;
import com.company.hr.employee.domain.EmployeeEmailUniquenessService;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.share.application.DomainEventPublisher;
import com.company.hr.share.domain.DomainEvent;
import com.company.hr.share.domain.PageQuery;
import com.company.hr.share.domain.PageResult;

class CreateEmployeeUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-10T12:00:00Z");

    private InMemoryEmployeeRepository repository;
    private RecordingEventPublisher publisher;
    private CreateEmployeeUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryEmployeeRepository();
        publisher = new RecordingEventPublisher();
        useCase = new CreateEmployeeUseCase(repository,
                new EmployeeEmailUniquenessService(repository),
                publisher,
                Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    @DisplayName("AC-02/REQ-10: colaborador novo é salvo e EmployeeCreatedEvent é publicado")
    void createsEmployeeAndPublishesEvent() {
        EmployeeId id = useCase.execute(command("ana.souza@company.com"));

        assertThat(repository.findById(id)).isPresent();
        assertThat(publisher.events).hasSize(1);
        assertThat(publisher.events.get(0)).isInstanceOf(EmployeeCreatedEvent.class);
    }

    @Test
    @DisplayName("AC-02: e-mail duplicado (sem diferença de caixa) é rejeitado sem salvar nem publicar")
    void duplicateEmailIsRejectedWithoutSideEffects() {
        useCase.execute(command("ana.souza@company.com"));
        publisher.events.clear();

        assertThatThrownBy(() -> useCase.execute(command("ANA.SOUZA@company.com")))
                .isInstanceOf(EmailAlreadyInUseException.class);
        assertThat(repository.items).hasSize(1);
        assertThat(publisher.events).isEmpty();
    }

    private static CreateEmployeeCommand command(String email) {
        return new CreateEmployeeCommand("Ana Souza", email, UUID.randomUUID(), UUID.randomUUID());
    }

    /** Fake em memória: sem Mockito, conforme a skill test-strategy. */
    static final class InMemoryEmployeeRepository implements EmployeeRepository {
        final List<Employee> items = new ArrayList<>();

        @Override
        public Employee save(Employee employee) {
            items.add(employee);
            return employee;
        }

        @Override
        public Optional<Employee> findById(EmployeeId id) {
            return items.stream().filter(e -> e.id().equals(id)).findFirst();
        }

        @Override
        public boolean existsByEmail(Email email) {
            return items.stream().anyMatch(e -> e.email().equals(email));
        }

        @Override
        public PageResult<Employee> findAll(PageQuery query) {
            throw new UnsupportedOperationException("não usado por CreateEmployeeUseCase");
        }

        @Override
        public List<Employee> searchByDepartmentName(String departmentName) {
            throw new UnsupportedOperationException("não usado por CreateEmployeeUseCase");
        }
    }

    static final class RecordingEventPublisher implements DomainEventPublisher {
        final List<DomainEvent> events = new ArrayList<>();

        @Override
        public void publishAll(List<DomainEvent> newEvents) {
            events.addAll(newEvents);
        }
    }
}
