package com.company.hr.employee.domain;


import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.company.hr.share.domain.DomainException;

class EmailTest {

    @Test
    void normaliza_para_minusculas_e_remove_espacos() {
        assertThat(new Email("  Ana.Souza@Company.COM ").value()).isEqualTo("ana.souza@company.com");
    }

    @Test
    void emails_equivalentes_sao_iguais() {
        assertThat(new Email("ANA@x.com")).isEqualTo(new Email("ana@x.com"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "   ", "sem-arroba", "@sem-usuario.com", "usuario@", "a@b", "a b@c.com"})
    void rejeita_emails_invalidos(String invalid) {
        assertThatThrownBy(() -> new Email(invalid)).isInstanceOf(DomainException.class);
    }

    @Test
    void rejeita_nulo() {
        assertThatThrownBy(() -> new Email(null)).isInstanceOf(DomainException.class);
    }
}