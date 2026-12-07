package com.company.hr.position.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.context.annotation.Import;

import com.company.hr.position.domain.Position;
import com.company.hr.position.domain.PositionId;
import com.company.hr.position.domain.PositionLevel;
import com.company.hr.position.domain.PositionRepository;
import com.company.hr.support.PostgresTestConfig;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({PostgresTestConfig.class, PositionJpaAdapter.class})
class PositionJpaAdapterTest {

    @Autowired
    private PositionRepository positions;

    @Autowired
    private TestEntityManager em;

    @Test
    @DisplayName("REQ-02: Given cargo novo, When salvo e buscado por id, Then devolve título e nível")
    void salvaEBuscaPorId() {
        // Given
        var position = Position.create(PositionId.generate(), "Analista de RH", PositionLevel.PLENO);

        // When
        positions.save(position);
        em.flush();
        em.clear(); // força leitura do banco

        // Then
        assertThat(positions.findById(position.id())).hasValueSatisfying(found -> {
            assertThat(found.id()).isEqualTo(position.id());
            assertThat(found.title()).isEqualTo("Analista de RH");
            assertThat(found.level()).isEqualTo(PositionLevel.PLENO);
        });
    }

    @Test
    @DisplayName("REQ-02: Given id inexistente, When buscado, Then devolve vazio")
    void idInexistenteDevolveVazio() {
        assertThat(positions.findById(PositionId.generate())).isEmpty();
    }

    @Test
    @DisplayName("REQ-16: Given cargo salvo, When buscado por título+nível, Then devolve o cargo; nível diferente do "
            + "mesmo título devolve vazio; par repetido devolve todos (ambiguidade tratada no use case)")
    void buscaPorTituloENivel() {
        // Given
        positions.save(Position.create(PositionId.generate(), "Analista de RH", PositionLevel.JUNIOR));
        positions.save(Position.create(PositionId.generate(), "Analista de RH", PositionLevel.JUNIOR));
        em.flush();
        em.clear();

        // When / Then
        assertThat(positions.findAllByTitleAndLevel("Analista de RH", PositionLevel.JUNIOR)).hasSize(2);
        assertThat(positions.findAllByTitleAndLevel("Analista de RH", PositionLevel.SENIOR)).isEmpty();
        assertThat(positions.findAllByTitleAndLevel("Título Inexistente", PositionLevel.JUNIOR)).isEmpty();
    }
}
