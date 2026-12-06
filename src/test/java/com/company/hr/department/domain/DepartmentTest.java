package com.company.hr.department.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import com.company.hr.share.domain.DomainException;

class DepartmentTest {

    @Test
    @DisplayName("REQ-01: cria departamento com nome e centro de custo normalizados")
    void criaComDadosNormalizados() {
        Department department = Department.create(DepartmentId.generate(), "  RH  ", " CC-100 ");

        assertThat(department.name()).isEqualTo("RH");
        assertThat(department.costCenterCode()).isEqualTo("CC-100");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("REQ-01: nome obrigatório (nulo, vazio ou em branco é rejeitado)")
    void rejeitaNomeEmBranco(String name) {
        assertThatThrownBy(() -> Department.create(DepartmentId.generate(), name, "CC-100"))
                .isInstanceOf(DomainException.class)
                .hasMessageContaining("Nome");
    }

    @Test
    @DisplayName("REQ-01: nome com mais de 120 caracteres é rejeitado")
    void rejeitaNomeAcimaDoLimite() {
        String longName = "a".repeat(121);

        assertThatThrownBy(() -> Department.create(DepartmentId.generate(), longName, "CC-100"))
                .isInstanceOf(DomainException.class);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    @DisplayName("REQ-01: centro de custo obrigatório (nulo, vazio ou em branco é rejeitado)")
    void rejeitaCentroDeCustoEmBranco(String costCenter) {
        assertThatThrownBy(() -> Department.create(DepartmentId.generate(), "RH", costCenter))
                .isInstanceOf(DomainException.class);
    }

    @Test
    @DisplayName("REQ-01: centro de custo com mais de 30 caracteres é rejeitado")
    void rejeitaCentroDeCustoAcimaDoLimite() {
        String longCostCenter = "c".repeat(31);

        assertThatThrownBy(() -> Department.create(DepartmentId.generate(), "RH", longCostCenter))
                .isInstanceOf(DomainException.class);
    }
}
