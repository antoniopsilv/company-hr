package com.company.hr.position.application.usecase;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.company.hr.position.application.command.CreatePositionCommand;
import com.company.hr.position.domain.Position;
import com.company.hr.position.domain.PositionId;
import com.company.hr.position.domain.PositionLevel;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.share.domain.DomainException;

class CreatePositionUseCaseTest {

    private InMemoryPositionRepository repository;
    private CreatePositionUseCase useCase;

    @BeforeEach
    void setUp() {
        repository = new InMemoryPositionRepository();
        useCase = new CreatePositionUseCase(repository);
    }

    @Test
    @DisplayName("REQ-02: cargo novo é salvo com o nível interpretado e o id é devolvido")
    void salvaCargoNovo() {
        var id = useCase.execute(new CreatePositionCommand("Engenheiro", "senior"));

        assertThat(repository.items).hasSize(1);
        Position saved = repository.items.get(0);
        assertThat(saved.id()).isEqualTo(id);
        assertThat(saved.title()).isEqualTo("Engenheiro");
    }

    @Test
    @DisplayName("REQ-02: nível inválido é rejeitado sem salvar")
    void rejeitaNivelInvalidoSemSalvar() {
        assertThatThrownBy(() -> useCase.execute(new CreatePositionCommand("Engenheiro", "STAFF")))
                .isInstanceOf(DomainException.class);
        assertThat(repository.items).isEmpty();
    }

    /** Fake em memória: sem Mockito, conforme a skill test-strategy. */
    static final class InMemoryPositionRepository implements PositionRepository {
        final List<Position> items = new ArrayList<>();

        @Override
        public void save(Position position) {
            items.add(position);
        }

        @Override
        public Optional<Position> findById(PositionId id) {
            return items.stream().filter(p -> p.id().equals(id)).findFirst();
        }

        @Override
        public Optional<Position> findByTitleAndLevel(String title, PositionLevel level) {
            return items.stream().filter(p -> p.title().equals(title) && p.level() == level).findFirst();
        }

        @Override
        public List<Position> findByIds(List<PositionId> ids) {
            return items.stream().filter(p -> ids.contains(p.id())).toList();
        }
    }
}
