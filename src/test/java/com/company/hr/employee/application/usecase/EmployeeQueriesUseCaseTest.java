package com.company.hr.employee.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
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
import com.company.hr.employee.application.query.EmployeeView;
import com.company.hr.employee.application.query.ListEmployeesQuery;
import com.company.hr.employee.application.query.SearchEmployeesQuery;
import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.position.domain.Position;
import com.company.hr.position.domain.PositionId;
import com.company.hr.position.domain.PositionLevel;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.share.application.ApplicationException;
import com.company.hr.share.domain.DomainException;

class EmployeeQueriesUseCaseTest {

    private static final Instant T0 = Instant.parse("2026-01-10T12:00:00Z");

    private InMemoryEmployeeRepository repository;
    private ListEmployeesUseCase list;
    private SearchEmployeesUseCase search;
    private InMemoryPositionRepository positionRepository;
    private NamesOnlyDepartmentRepository departmentRepository;
    private UUID rh;
    private UUID financeiro;

    @BeforeEach
    void setUp() {
        repository = new InMemoryEmployeeRepository();
        departmentRepository = new NamesOnlyDepartmentRepository();
        var departments = departmentRepository;
        positionRepository = new InMemoryPositionRepository();
        list = new ListEmployeesUseCase(repository, departments, positionRepository);
        search = new SearchEmployeesUseCase(repository, departments, positionRepository);
        rh = UUID.randomUUID();
        financeiro = UUID.randomUUID();
        repository.departmentNames.put(rh, "RH");
        repository.departmentNames.put(financeiro, "Financeiro");
        departments.items.add(Department.create(new DepartmentId(rh), "RH", "CC-100"));
        departments.items.add(Department.create(new DepartmentId(financeiro), "Financeiro", "CC-200"));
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
        assertThat(page.content()).extracting(EmployeeView::name).containsExactly("Ana", "Bruno");
        assertThat(page.content()).extracting(EmployeeView::departmentName).containsExactly("RH", "RH");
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

        assertThat(page.content()).extracting(EmployeeView::name).containsExactly("Carla");
        assertThat(page.content()).extracting(EmployeeView::departmentName).containsExactly("Financeiro");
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

        assertThat(found).extracting(EmployeeView::name).containsExactly("Ana");
        assertThat(found).extracting(EmployeeView::departmentName).containsExactly("RH");
    }

    @Test
    @DisplayName("AC-14 (REQ-17): Given colaboradores com cargos, When lista e busca, Then trazem título e nível já resolvidos")
    void enrichesWithPositionTitleAndLevel() {
        var pleno = Position.create(new PositionId(UUID.randomUUID()), "Analista de RH", PositionLevel.PLENO);
        var senior = Position.create(new PositionId(UUID.randomUUID()), "Analista de RH", PositionLevel.SENIOR);
        positionRepository.items.add(pleno);
        positionRepository.items.add(senior);
        repository.save(Employee.create(EmployeeId.generate(), "Ana", new Email("ana@example.com"), rh,
                pleno.id().value(), T0));
        repository.save(Employee.create(EmployeeId.generate(), "Bruno", new Email("bruno@example.com"), rh,
                senior.id().value(), T0.plusSeconds(60)));

        var page = list.execute(new ListEmployeesQuery(0, 20));
        assertThat(page.content()).extracting(EmployeeView::positionTitle)
                .containsExactly("Analista de RH", "Analista de RH");
        assertThat(page.content()).extracting(EmployeeView::positionLevel)
                .containsExactly("PLENO", "SENIOR");

        var found = search.execute(new SearchEmployeesQuery("RH"));
        assertThat(found).extracting(EmployeeView::positionLevel).containsExactly("PLENO", "SENIOR");
    }

    @Test
    @DisplayName("AC-15 (REQ-17): Given 3 colaboradores em 2 cargos, When lista, Then resolve em lote (1 consulta por tipo) sem consulta por colaborador")
    void resolvesReferencesInBatchWithoutNPlusOne() {
        var pleno = Position.create(new PositionId(UUID.randomUUID()), "Analista", PositionLevel.PLENO);
        var senior = Position.create(new PositionId(UUID.randomUUID()), "Analista", PositionLevel.SENIOR);
        positionRepository.items.add(pleno);
        positionRepository.items.add(senior);
        repository.save(Employee.create(EmployeeId.generate(), "Ana", new Email("ana@example.com"), rh,
                pleno.id().value(), T0));
        repository.save(Employee.create(EmployeeId.generate(), "Bruno", new Email("bruno@example.com"), rh,
                senior.id().value(), T0.plusSeconds(60)));
        repository.save(Employee.create(EmployeeId.generate(), "Carla", new Email("carla@example.com"), financeiro,
                pleno.id().value(), T0.plusSeconds(120)));

        list.execute(new ListEmployeesQuery(0, 20));

        assertThat(departmentRepository.findByIdsCalls).isEqualTo(1);
        assertThat(positionRepository.findByIdsCalls).isEqualTo(1);
        assertThat(departmentRepository.findByIdCalls).isZero();
        assertThat(positionRepository.findByIdCalls).isZero();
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

    /** Fake mínimo: só precisa resolver o nome do departamento para o REQ-17. */
    static final class NamesOnlyDepartmentRepository implements DepartmentRepository {
        final List<Department> items = new ArrayList<>();
        int findByIdCalls;
        int findByIdsCalls;

        @Override
        public void save(Department department) {
            items.add(department);
        }

        @Override
        public Optional<Department> findById(DepartmentId id) {
            findByIdCalls++;
            return items.stream().filter(d -> d.id().equals(id)).findFirst();
        }

        @Override
        public boolean existsByName(String name) {
            return items.stream().anyMatch(d -> d.name().equals(name));
        }

        @Override
        public Optional<Department> findByName(String name) {
            return items.stream().filter(d -> d.name().equals(name)).findFirst();
        }

        @Override
        public List<Department> findByIds(List<DepartmentId> ids) {
            findByIdsCalls++;
            return items.stream().filter(d -> ids.contains(d.id())).toList();
        }
    }

    /** Fake mínimo: só precisa resolver cargos por id em lote para o REQ-17. */
    static final class InMemoryPositionRepository implements PositionRepository {
        final List<Position> items = new ArrayList<>();
        int findByIdCalls;
        int findByIdsCalls;

        @Override
        public void save(Position position) {
            items.add(position);
        }

        @Override
        public Optional<Position> findById(PositionId id) {
            findByIdCalls++;
            return items.stream().filter(p -> p.id().equals(id)).findFirst();
        }

        @Override
        public Optional<Position> findByTitleAndLevel(String title, PositionLevel level) {
            throw new UnsupportedOperationException("não usado por ListEmployeesUseCase/SearchEmployeesUseCase");
        }

        @Override
        public List<Position> findByIds(List<PositionId> ids) {
            findByIdsCalls++;
            return items.stream().filter(p -> ids.contains(p.id())).toList();
        }
    }
}
