package com.company.hr.position.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.company.hr.share.domain.DomainException;

class PositionTest {

    @Test
    @DisplayName("REQ-02: cria cargo com título normalizado e nível válido")
    void criaComDadosNormalizados() {
        Position position = Position.create(PositionId.generate(), "  Analista  ", PositionLevel.PLENO);

        assertThat(position.title()).isEqualTo("Analista");
        assertThat(position.level()).isEqualTo(PositionLevel.PLENO);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("REQ-02: título obrigatório (nulo, vazio ou em branco é rejeitado)")
    void rejeitaTituloEmBranco(String title) {
        assertThatThrownBy(() -> Position.create(PositionId.generate(), title, PositionLevel.JUNIOR))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Título");
    }

    @Test
    @DisplayName("REQ-02: título com mais de 120 caracteres é rejeitado")
    void rejeitaTituloAcimaDoLimite() {
        String longTitle = "a".repeat(121);

        assertThatThrownBy(() -> Position.create(PositionId.generate(), longTitle, PositionLevel.JUNIOR))
                .isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("REQ-02: nível aceita apenas JUNIOR, PLENO ou SENIOR (sem diferença de caixa)")
    void interpretaNivelIgnorandoCaixa() {
        assertThat(PositionLevel.parse("senior")).isEqualTo(PositionLevel.SENIOR);
        assertThat(PositionLevel.parse(" Junior ")).isEqualTo(PositionLevel.JUNIOR);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "STAFF", "GERENTE"})
    @DisplayName("REQ-02: nível desconhecido ou ausente é rejeitado")
    void rejeitaNivelInvalido(String level) {
        assertThatThrownBy(() -> PositionLevel.parse(level))
                .isInstanceOf(DomainException.class);
    }
}
