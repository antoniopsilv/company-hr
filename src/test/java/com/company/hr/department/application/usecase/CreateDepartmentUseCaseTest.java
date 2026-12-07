package com.company.hr.department.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.company.hr.department.application.command.CreateDepartmentCommand;
import com.company.hr.department.application.exception.DepartmentNameAlreadyInUseException;
import com.company.hr.department.domain.Department;
import com.company.hr.department.domain.DepartmentId;
import com.company.hr.department.domain.DepartmentRepository;

class CreateDepartmentUseCaseTest {

    private InMemoryDepartmentRepository repository;
    private CreateDepartmentUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryDepartmentRepository();
        useCase = new CreateDepartmentUseCase(repository);
    }

    @Test
    @DisplayName("REQ-01: departamento novo é salvo e o id é devolvido")
    void salvaDepartamentoNovo() {
        DepartmentId id = useCase.execute(new CreateDepartmentCommand("RH", "CC-100"));

        assertThat(repository.items).hasSize(1);
        assertThat(repository.items.get(0).id()).isEqualTo(id);
    }

    @Test
    @DisplayName("AC-01: nome duplicado é rejeitado com conflito, sem salvar")
    void rejeitaNomeDuplicado() {
        useCase.execute(new CreateDepartmentCommand("RH", "CC-100"));

        assertThatThrownBy(() -> useCase.execute(new CreateDepartmentCommand("  RH  ", "CC-200")))
                .isInstanceOf(DepartmentNameAlreadyInUseException.class);
        assertThat(repository.items).hasSize(1);
    }

    /** Fake em memória: sem Mockito, conforme a skill test-strategy. */
    static final class InMemoryDepartmentRepository implements DepartmentRepository {
        final List<Department> items = new ArrayList<>();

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

        @Override
        public Optional<Department> findByName(String name) {
            return items.stream().filter(d -> d.name().equals(name)).findFirst();
        }

        @Override
        public List<Department> findByIds(List<DepartmentId> ids) {
            return items.stream().filter(d -> ids.contains(d.id())).toList();
        }
    }
}
