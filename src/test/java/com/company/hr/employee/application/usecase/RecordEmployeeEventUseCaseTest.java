package com.company.hr.employee.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.company.hr.employee.application.command.RecordEmployeeEventCommand;
import com.company.hr.employee.application.port.EmployeeEventStore;

class RecordEmployeeEventUseCaseTest {

    private static final Instant OCCURRED = Instant.parse("2026-01-10T12:00:00Z");

    private InMemoryEventStore store;
    private RecordEmployeeEventUseCase useCase;

    @BeforeEach
    void setUp() {
        store = new InMemoryEventStore();
        useCase = new RecordEmployeeEventUseCase(store);
    }

    @Test
    @DisplayName("REQ-15: Given evento recebido, When registrado, Then grava histórico com id = eventId")
    void recordsHistoryWithEventIdAsKey() {
        // Given
        var command = command(UUID.randomUUID());

        // When
        boolean recorded = useCase.execute(command);

        // Then
        assertThat(recorded).isTrue();
        assertThat(store.rows).singleElement().isEqualTo(command);
    }

    @Test
    @DisplayName("AC-06: Given mesmo evento entregue duas vezes, When registrado de novo, Then não duplica e informa duplicata")
    void redeliveredEventDoesNotDuplicate() {
        // Given
        var command = command(UUID.randomUUID());
        useCase.execute(command);

        // When
        boolean second = useCase.execute(command);

        // Then
        assertThat(second).isFalse();
        assertThat(store.rows).hasSize(1);
    }

    @Test
    @DisplayName("REQ-15: Given eventos diferentes do mesmo colaborador, When registrados, Then todos entram no histórico")
    void differentEventsAreAllRecorded() {
        var employeeId = UUID.randomUUID();

        useCase.execute(new RecordEmployeeEventCommand(UUID.randomUUID(), employeeId, "EmployeeCreated", "{}", OCCURRED));
        useCase.execute(new RecordEmployeeEventCommand(UUID.randomUUID(), employeeId, "EmployeeStatusChanged", "{}", OCCURRED));

        assertThat(store.rows).hasSize(2);
    }

    private static RecordEmployeeEventCommand command(UUID eventId) {
        return new RecordEmployeeEventCommand(eventId, UUID.randomUUID(), "EmployeeCreated", "{\"k\":1}", OCCURRED);
    }

    /** Fake em memória com a mesma semântica idempotente do adapter (ON CONFLICT DO NOTHING). */
    static final class InMemoryEventStore implements EmployeeEventStore {
        final List<RecordEmployeeEventCommand> rows = new ArrayList<>();
        private final Set<UUID> ids = new HashSet<>();

        @Override
        public boolean saveIfAbsent(RecordEmployeeEventCommand event) {
            if (!ids.add(event.eventId())) {
                return false;
            }
            rows.add(event);
            return true;
        }
    }
}
