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

import com.company.hr.department.domain.Department;
import com.company.hr.department.domain.DepartmentId;
import com.company.hr.department.domain.DepartmentRepository;
import com.company.hr.employee.application.command.CreateEmployeeCommand;
import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.EmailAlreadyInUseException;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeCreatedEvent;
import com.company.hr.employee.domain.EmployeeEmailUniquenessService;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.employee.domain.EmployeeStatus;
import com.company.hr.position.domain.Position;
import com.company.hr.position.domain.PositionId;
import com.company.hr.position.domain.PositionLevel;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.share.application.DomainEventPublisher;
import com.company.hr.share.domain.ConflictException;
import com.company.hr.share.domain.DomainEvent;
import com.company.hr.share.domain.DomainException;
import com.company.hr.share.domain.PageQuery;
import com.company.hr.share.domain.PageResult;

class CreateEmployeeUseCaseTest {

    private static final Instant NOW = Instant.parse("2026-01-10T12:00:00Z");

    private InMemoryEmployeeRepository repository;
    private InMemoryDepartmentRepository departments;
    private InMemoryPositionRepository positions;
    private RecordingEventPublisher publisher;
    private CreateEmployeeUseCase useCase;
    private DepartmentId departmentId;
    private PositionId positionId;

    @BeforeEach
    void setUp() {
        repository = new InMemoryEmployeeRepository();
        departments = new InMemoryDepartmentRepository();
        positions = new InMemoryPositionRepository();
        publisher = new RecordingEventPublisher();
        useCase = new CreateEmployeeUseCase(repository,
                new EmployeeEmailUniquenessService(repository),
                departments,
                positions,
                publisher,
                Clock.fixed(NOW, ZoneOffset.UTC));

        departmentId = DepartmentId.generate();
        departments.save(Department.create(departmentId, "RH", "CC-100"));
        positionId = PositionId.generate();
        positions.save(Position.create(positionId, "Analista", PositionLevel.PLENO));
    }

    @Test
    @DisplayName("REQ-03/REQ-10: Given dados válidos, When cria colaborador, Then salva e publica EmployeeCreatedEvent")
    void createsEmployeeAndPublishesEvent() {
        // When
        EmployeeId id = useCase.execute(command("ana.souza@example.com"));

        // Then
        assertThat(repository.findById(id)).isPresent();
        assertThat(publisher.events).hasSize(1);
        assertThat(publisher.events.get(0)).isInstanceOf(EmployeeCreatedEvent.class);
    }

    @Test
    @DisplayName("AC-09/REQ-07: Given colaborador novo, When criado, Then status é ACTIVE e createdAt vem do relógio")
    void newEmployeeIsActiveWithClockTimestamp() {
        // When
        EmployeeId id = useCase.execute(command("ana.souza@example.com"));

        // Then
        var saved = repository.findById(id).orElseThrow();
        assertThat(saved.status()).isEqualTo(EmployeeStatus.ACTIVE);
        assertThat(saved.createdAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("AC-10: Given e-mail com maiúsculas, When criado, Then é normalizado em minúsculas")
    void emailIsNormalized() {
        // When
        EmployeeId id = useCase.execute(command("Ana.Souza@Example.COM"));

        // Then
        assertThat(repository.findById(id).orElseThrow().email().value()).isEqualTo("ana.souza@example.com");
    }

    @Test
    @DisplayName("AC-02/AC-10: Given e-mail já usado (outra caixa), When cria, Then conflito (409) sem salvar nem publicar")
    void duplicateEmailIsRejectedWithoutSideEffects() {
        // Given
        useCase.execute(command("ana.souza@example.com"));
        publisher.events.clear();

        // When / Then
        assertThatThrownBy(() -> useCase.execute(command("ANA.SOUZA@example.com")))
                .isInstanceOf(EmailAlreadyInUseException.class)
                .isInstanceOf(ConflictException.class);
        assertThat(repository.items).hasSize(1);
        assertThat(publisher.events).isEmpty();
    }

    @Test
    @DisplayName("AC-02: Given department inexistente, When cria, Then erro de negócio (422) sem salvar nem publicar")
    void unknownDepartmentIsRejected() {
        // Given
        var command = new CreateEmployeeCommand("Ana Souza", "ana@example.com", UUID.randomUUID(), positionId.value());

        // When / Then
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOfSatisfying(DomainException.class,
                        e -> assertThat(e.code()).isEqualTo("DEPARTMENT_NOT_FOUND"));
        assertThat(repository.items).isEmpty();
        assertThat(publisher.events).isEmpty();
    }

    @Test
    @DisplayName("AC-02: Given position inexistente, When cria, Then erro de negócio (422) sem salvar nem publicar")
    void unknownPositionIsRejected() {
        // Given
        var command = new CreateEmployeeCommand("Ana Souza", "ana@example.com", departmentId.value(), UUID.randomUUID());

        // When / Then
        assertThatThrownBy(() -> useCase.execute(command))
                .isInstanceOfSatisfying(DomainException.class,
                        e -> assertThat(e.code()).isEqualTo("POSITION_NOT_FOUND"));
        assertThat(repository.items).isEmpty();
        assertThat(publisher.events).isEmpty();
    }

    @Test
    @DisplayName("AC-10: Given e-mail malformado, When cria, Then erro de negócio (422) sem salvar nem publicar")
    void malformedEmailIsRejected() {
        assertThatThrownBy(() -> useCase.execute(command("nao-e-um-email")))
                .isInstanceOf(DomainException.class);
        assertThat(repository.items).isEmpty();
        assertThat(publisher.events).isEmpty();
    }

    private CreateEmployeeCommand command(String email) {
        return new CreateEmployeeCommand("Ana Souza", email, departmentId.value(), positionId.value());
    }

    /** Fakes em memória: sem Mockito, conforme a skill test-strategy. */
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

    static final class InMemoryDepartmentRepository implements DepartmentRepository {
        private final List<Department> items = new ArrayList<>();

        @Override
        public void save(Department department) {
            items.add(department);
        }

        @Override
        public Optional<Department> findById(DepartmentId id) {
            return items.stream().filter(d -> d.id().equals(id)).findFirst();
        }

        @Override
        public boolean existsByName(String name) {
            return items.stream().anyMatch(d -> d.name().equals(name));
        }
    }

    static final class InMemoryPositionRepository implements PositionRepository {
        private final List<Position> items = new ArrayList<>();

        @Override
        public void save(Position position) {
            items.add(position);
        }

        @Override
        public Optional<Position> findById(PositionId id) {
            return items.stream().filter(p -> p.id().equals(id)).findFirst();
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