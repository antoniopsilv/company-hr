package com.company.hr.employee.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.company.hr.department.domain.Department;
import com.company.hr.department.domain.DepartmentId;
import com.company.hr.department.domain.DepartmentRepository;
import com.company.hr.department.infrastructure.persistence.DepartmentJpaAdapter;
import com.company.hr.employee.domain.Email;
import com.company.hr.employee.domain.Employee;
import com.company.hr.employee.domain.EmployeeId;
import com.company.hr.employee.domain.EmployeeRepository;
import com.company.hr.employee.domain.EmployeeStatus;
import com.company.hr.position.domain.Position;
import com.company.hr.position.domain.PositionId;
import com.company.hr.position.domain.PositionLevel;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.position.infrastructure.persistence.PositionJpaAdapter;
import com.company.hr.share.domain.PageQuery;
import com.company.hr.share.domain.PageResult;
import com.company.hr.support.PostgresTestConfig;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({PostgresTestConfig.class, EmployeeJpaAdapter.class, DepartmentJpaAdapter.class, PositionJpaAdapter.class})
class EmployeeJpaAdapterTest {

    private static final Instant T0 = Instant.parse("2026-01-10T12:00:00Z");

    @Autowired
    private EmployeeRepository employees;

    @Autowired
    private DepartmentRepository departments;

    @Autowired
    private PositionRepository positions;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("REQ-03: Given colaborador novo, When salvo e buscado por id, Then devolve dados e status ACTIVE")
    void salvaEBuscaPorId() {
        // Given
        var departmentId = saveDepartment("RH");
        var positionId = savePosition();
        var employee = newEmployee("Ana Souza", "ana.souza@example.com", departmentId, positionId, T0);

        // When
        employees.save(employee);
        em.flush();
        em.clear(); // força leitura do banco

        // Then
        assertThat(employees.findById(employee.id())).hasValueSatisfying(found -> {
            assertThat(found.id()).isEqualTo(employee.id());
            assertThat(found.name()).isEqualTo("Ana Souza");
            assertThat(found.email()).isEqualTo(new Email("ana.souza@example.com"));
            assertThat(found.departmentId()).isEqualTo(departmentId.value());
            assertThat(found.positionId()).isEqualTo(positionId.value());
            assertThat(found.status()).isEqualTo(EmployeeStatus.ACTIVE);
            assertThat(found.createdAt()).isEqualTo(T0);
        });
    }

    @Test
    @DisplayName("REQ-06: Given colaborador salvo, When inativado e salvo de novo, Then o banco devolve INACTIVE")
    void persisteInativacao() {
        // Given
        var departmentId = saveDepartment("RH");
        var positionId = savePosition();
        var employee = newEmployee("Ana Souza", "ana.inativa@example.com", departmentId, positionId, T0);
        employees.save(employee);
        em.flush();
        em.clear();

        // When
        var loaded = employees.findById(employee.id()).orElseThrow();
        loaded.inactivate(T0.plusSeconds(60));
        employees.save(loaded);
        em.flush();
        em.clear();

        // Then
        assertThat(employees.findById(employee.id()).orElseThrow().status()).isEqualTo(EmployeeStatus.INACTIVE);
    }

    @Test
    @DisplayName("REQ-03: Given id inexistente, When buscado, Then devolve vazio")
    void idInexistenteDevolveVazio() {
        assertThat(employees.findById(EmployeeId.generate())).isEmpty();
    }

    @Test
    @DisplayName("AC-02/AC-10: Given e-mail já salvo, When consultado em outra caixa, Then existsByEmail é verdadeiro; e-mail novo, falso")
    void existsByEmailNormalizado() {
        // Given
        var departmentId = saveDepartment("Financeiro");
        var positionId = savePosition();
        employees.save(newEmployee("Bruno Lima", "bruno.lima@example.com", departmentId, positionId, T0));

        // When / Then
        assertThat(employees.existsByEmail(new Email("BRUNO.LIMA@example.com"))).isTrue();
        assertThat(employees.existsByEmail(new Email("outra.pessoa@example.com"))).isFalse();
    }

    @Test
    @DisplayName("REQ-04: Given três colaboradores, When listados por página, Then ordena por createdAt e informa o total")
    void listaPaginadaOrdenadaPorCriacao() {
        // Given
        var departmentId = saveDepartment("Operações");
        var positionId = savePosition();
        employees.save(newEmployee("Carla", "carla@example.com", departmentId, positionId, T0.plusSeconds(120)));
        employees.save(newEmployee("Diego", "diego@example.com", departmentId, positionId, T0));
        employees.save(newEmployee("Elisa", "elisa@example.com", departmentId, positionId, T0.plusSeconds(60)));
        em.flush();
        em.clear();

        // When
        PageResult<Employee> firstPage = employees.findAll(new PageQuery(0, 2));
        PageResult<Employee> secondPage = employees.findAll(new PageQuery(1, 2));

        // Then
        assertThat(firstPage.totalElements()).isEqualTo(3L);
        assertThat(firstPage.page()).isZero();
        assertThat(firstPage.size()).isEqualTo(2);
        assertThat(firstPage.content()).extracting(Employee::name).containsExactly("Diego", "Elisa");
        assertThat(secondPage.content()).extracting(Employee::name).containsExactly("Carla");
    }

    @Test
    @DisplayName("REQ-05: Given colaboradores em RH e Financeiro, When buscados por RH, Then devolve apenas os do RH")
    void buscaPorNomeDoDepartamento() {
        // Given
        var rh = saveDepartment("RH");
        var financeiro = saveDepartment("Financeiro");
        var positionId = savePosition();
        employees.save(newEmployee("Fernanda", "fernanda@example.com", rh, positionId, T0));
        employees.save(newEmployee("Gustavo", "gustavo@example.com", rh, positionId, T0));
        employees.save(newEmployee("Helena", "helena@example.com", financeiro, positionId, T0));
        em.flush();
        em.clear();

        // When
        var found = employees.searchByDepartmentName("RH");

        // Then
        assertThat(found).extracting(Employee::name).containsExactlyInAnyOrder("Fernanda", "Gustavo");
    }

    @Test
    @DisplayName("AC-04: Given departamento sem colaboradores, When buscado, Then devolve lista vazia")
    void departamentoSemColaboradoresDevolveVazio() {
        saveDepartment("Jurídico");

        assertThat(employees.searchByDepartmentName("Jurídico")).isEmpty();
    }

    @Test
    @DisplayName("AC-04: Given departamento inexistente, When buscado, Then devolve lista vazia")
    void departamentoInexistenteDevolveVazio() {
        assertThat(employees.searchByDepartmentName("Inexistente")).isEmpty();
    }

    private DepartmentId saveDepartment(String name) {
        var id = DepartmentId.generate();
        departments.save(Department.create(id, name, "CC-" + UUID.randomUUID().toString().substring(0, 6)));
        return id;
    }

    private PositionId savePosition() {
        var id = PositionId.generate();
        positions.save(Position.create(id, "Analista de RH", PositionLevel.PLENO));
        return id;
    }

    private static Employee newEmployee(String name, String email, DepartmentId departmentId,
                                        PositionId positionId, Instant createdAt) {
        return Employee.create(EmployeeId.generate(), name, new Email(email),
                departmentId.value(), positionId.value(), createdAt);
    }
}
