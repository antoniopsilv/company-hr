package com.company.hr.share.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class PageQueryTest {

    @Test
    @DisplayName("REQ-04: Given página base zero e tamanho válido, When criada, Then preserva page e size")
    void criaPaginaValida() {
        var query = new PageQuery(0, 20);

        assertThat(query.page()).isZero();
        assertThat(query.size()).isEqualTo(20);
    }

    @Test
    @DisplayName("REQ-04: Given página negativa, When criada, Then é rejeitada")
    void paginaNegativaEhRejeitada() {
        assertThatThrownBy(() -> new PageQuery(-1, 20))
                .isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("REQ-04: Given tamanho zero ou acima de 100, When criada, Then é rejeitada")
    void tamanhoForaDoLimiteEhRejeitado() {
        assertThatThrownBy(() -> new PageQuery(0, 0)).isInstanceOf(DomainException.class);
        assertThatThrownBy(() -> new PageQuery(0, 101)).isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("REQ-04: Given resultado de página, When consultado, Then expõe conteúdo e total")
    void resultadoExpoeConteudoETotal() {
        var result = new PageResult<>(List.of("ana", "bruno"), 0, 2, 5L);

        assertThat(result.content()).containsExactly("ana", "bruno");
        assertThat(result.page()).isZero();
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.totalElements()).isEqualTo(5L);
    }
}
