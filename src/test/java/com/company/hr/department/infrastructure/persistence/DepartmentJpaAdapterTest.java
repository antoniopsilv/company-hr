package com.company.hr.department.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import com.company.hr.department.domain.Department;
import com.company.hr.department.domain.DepartmentId;
import com.company.hr.department.domain.DepartmentRepository;
import com.company.hr.support.PostgresTestConfig;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({PostgresTestConfig.class, DepartmentJpaAdapter.class})
class DepartmentJpaAdapterTest {

    @Autowired
    private DepartmentRepository departments;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("REQ-01: Given departamento novo, When salvo e buscado por id, Then devolve nome e centro de custo")
    void salvaEBuscaPorId() {
        // Given
        var department = Department.create(DepartmentId.generate(), "RH", "CC-100");

        // When
        departments.save(department);
        em.flush();
        em.clear(); // força leitura do banco

        // Then
        assertThat(departments.findById(department.id())).hasValueSatisfying(found -> {
            assertThat(found.id()).isEqualTo(department.id());
            assertThat(found.name()).isEqualTo("RH");
            assertThat(found.costCenterCode()).isEqualTo("CC-100");
        });
    }

    @Test
    @DisplayName("REQ-01: Given id inexistente, When buscado, Then devolve vazio")
    void idInexistenteDevolveVazio() {
        assertThat(departments.findById(DepartmentId.generate())).isEmpty();
    }

    @Test
    @DisplayName("AC-01: Given nome já salvo, When consultado, Then existsByName é verdadeiro; nome novo, falso")
    void existsByName() {
        // Given
        departments.save(Department.create(DepartmentId.generate(), "Financeiro", "CC-200"));

        // When / Then
        assertThat(departments.existsByName("Financeiro")).isTrue();
        assertThat(departments.existsByName("Jurídico")).isFalse();
    }

    @Test
    @DisplayName("AC-01: Given nome já persistido, When outro departamento com o mesmo nome é salvo, Then o banco rejeita")
    void nomeDuplicadoEhRejeitadoPeloBanco() {
        // Given
        departments.save(Department.create(DepartmentId.generate(), "RH", "CC-100"));

        // When / Then
        assertThatThrownBy(() -> departments.save(Department.create(DepartmentId.generate(), "RH", "CC-999")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    @DisplayName("REQ-16: Given departamento salvo, When buscado por nome, Then devolve o departamento; nome inexistente devolve vazio")
    void buscaPorNome() {
        // Given
        departments.save(Department.create(DepartmentId.generate(), "Financeiro", "CC-200"));
        em.flush();
        em.clear();

        // When / Then
        assertThat(departments.findByName("Financeiro")).hasValueSatisfying(
                found -> assertThat(found.costCenterCode()).isEqualTo("CC-200"));
        assertThat(departments.findByName("Jurídico")).isEmpty();
    }
}
