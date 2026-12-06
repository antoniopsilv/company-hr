package com.company.hr.employee.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.company.hr.employee.application.query.ListEmployeesQuery;
import com.company.hr.employee.application.query.SearchEmployeesQuery;
import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.share.application.ApplicationException;
import com.company.hr.share.domain.DomainException;

class EmployeeQueriesUseCaseTest {

    private static final Instant T0 = Instant.parse("2026-01-10T12:00:00Z");

    private InMemoryEmployeeRepository repository;
    private ListEmployeesUseCase list;
    private SearchEmployeesUseCase search;
    private UUID rh;
    private UUID financeiro;

    @BeforeEach
    void setUp() {
        repository = new InMemoryEmployeeRepository();
        list = new ListEmployeesUseCase(repository);
        search = new SearchEmployeesUseCase(repository);
        rh = UUID.randomUUID();
        financeiro = UUID.randomUUID();
        repository.departmentNames.put(rh, "RH");
        repository.departmentNames.put(financeiro, "Financeiro");
    }

    @Test
    @DisplayName("REQ-04: Given 3 colaboradores, When lista página 0 de tamanho 2, Then devolve 2 itens e total 3")
    void listsFirstPage() {
        // Given
        add("Ana", "ana@example.com", rh, 0);
        add("Bruno", "bruno@example.com", rh, 1);
        add("Carla", "carla@example.com", financeiro, 2);

        // When
        var page = list.execute(new ListEmployeesQuery(0, 2));

        // Then
        assertThat(page.content()).extracting(Employee::name).containsExactly("Ana", "Bruno");
        assertThat(page.totalElements()).isEqualTo(3);
        assertThat(page.page()).isZero();
        assertThat(page.size()).isEqualTo(2);
    }

    @Test
    @DisplayName("REQ-04: Given 3 colaboradores, When lista a página 1, Then devolve o restante")
    void listsSecondPage() {
        add("Ana", "ana@example.com", rh, 0);
        add("Bruno", "bruno@example.com", rh, 1);
        add("Carla", "carla@example.com", financeiro, 2);

        var page = list.execute(new ListEmployeesQuery(1, 2));

        assertThat(page.content()).extracting(Employee::name).containsExactly("Carla");
    }

    @Test
    @DisplayName("REQ-04: Given tamanho de página inválido, When lista, Then erro de validação")
    void invalidPageSizeIsRejected() {
        assertThatThrownBy(() -> list.execute(new ListEmployeesQuery(0, 0))).isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("REQ-05: Given colaboradores em RH e Financeiro, When busca por RH, Then devolve só os do RH")
    void searchesByDepartmentName() {
        add("Ana", "ana@example.com", rh, 0);
        add("Carla", "carla@example.com", financeiro, 1);

        var found = search.execute(new SearchEmployeesQuery("RH"));

        assertThat(found).extracting(Employee::name).containsExactly("Ana");
    }

    @Test
    @DisplayName("AC-04: Given departamento sem colaboradores, When busca, Then lista vazia")
    void departmentWithoutEmployeesReturnsEmpty() {
        add("Ana", "ana@example.com", rh, 0);

        assertThat(search.execute(new SearchEmployeesQuery("Financeiro"))).isEmpty();
        assertThat(search.execute(new SearchEmployeesQuery("Inexistente"))).isEmpty();
    }

    @Test
    @DisplayName("AC-11/REQ-09: Given departamento ausente ou em branco, When busca, Then erro de filtro obrigatório (400)")
    void missingDepartmentIsRejected() {
        for (String department : new String[] {null, "", "   "}) {
            assertThatThrownBy(() -> search.execute(new SearchEmployeesQuery(department)))
                    .isInstanceOfSatisfying(ApplicationException.class,
                            e -> assertThat(e.code()).isEqualTo("DEPARTMENT_FILTER_REQUIRED"));
        }
    }

    private void add(String name, String email, UUID departmentId, int minutes) {
        repository.save(Employee.create(EmployeeId.generate(), name, new Email(email), departmentId,
                UUID.randomUUID(), T0.plusSeconds(60L * minutes)));
    }
}
