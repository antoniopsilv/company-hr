package com.company.hr.employee.domain;

import org.junit.jupiter.api.Test;

import com.company.hr.share.domain.DomainException;

import java.util.UUID;

import static com.company.hr.employee.domain.EmployeeFixtures.NOW;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EmployeeTest {

    @Test
    void criar_gera_colaborador_ativo_e_evento_de_criacao() {
        var employee = EmployeeFixtures.newEmployee();

        assertThat(employee.status()).isEqualTo(EmployeeStatus.ACTIVE);
        assertThat(employee.pullDomainEvents())
                .singleElement()
                .isInstanceOfSatisfying(EmployeeCreatedEvent.class, e -> {
                    assertThat(e.employeeId()).isEqualTo(employee.id());
                    assertThat(e.email()).isEqualTo(employee.email());
                    assertThat(e.occurredAt()).isEqualTo(NOW);
                });
    }

    @Test
    void inativar_muda_status_e_registra_evento_de_mudanca() {
        var employee = EmployeeFixtures.activeEmployee();

        employee.inactivate(NOW);

        assertThat(employee.status()).isEqualTo(EmployeeStatus.INACTIVE);
        assertThat(employee.pullDomainEvents())
                .singleElement()
                .isInstanceOfSatisfying(EmployeeStatusChangedEvent.class, e -> {
                    assertThat(e.previousStatus()).isEqualTo(EmployeeStatus.ACTIVE);
                    assertThat(e.newStatus()).isEqualTo(EmployeeStatus.INACTIVE);
                    assertThat(e.aggregateId()).isEqualTo(employee.id().value());
                });
    }

    @Test
    void inativar_duas_vezes_nao_gera_segundo_evento() {
        var employee = EmployeeFixtures.activeEmployee();
        employee.inactivate(NOW);
        employee.pullDomainEvents();

        employee.inactivate(NOW);

        assertThat(employee.pullDomainEvents()).isEmpty();
    }

    @Test
    void reativar_registra_evento_de_mudanca() {
        var employee = EmployeeFixtures.activeEmployee();
        employee.inactivate(NOW);
        employee.pullDomainEvents();

        employee.activate(NOW);

        assertThat(employee.status()).isEqualTo(EmployeeStatus.ACTIVE);
        assertThat(employee.pullDomainEvents()).hasSize(1);
    }

    @Test
    void pullDomainEvents_esvazia_a_lista() {
        var employee = EmployeeFixtures.newEmployee();

        assertThat(employee.pullDomainEvents()).hasSize(1);
        assertThat(employee.pullDomainEvents()).isEmpty();
    }

    @Test
    void reconstituir_nao_gera_eventos() {
        var employee = Employee.reconstitute(EmployeeId.generate(), "Ana Souza",
                new Email("ana@company.com"), UUID.randomUUID(), UUID.randomUUID(),
                EmployeeStatus.INACTIVE, NOW);

        assertThat(employee.pullDomainEvents()).isEmpty();
        assertThat(employee.status()).isEqualTo(EmployeeStatus.INACTIVE);
    }

    @Test
    void nome_e_normalizado_e_obrigatorio() {
        var employee = Employee.create(EmployeeId.generate(), "  Ana Souza  ",
                new Email("ana@company.com"), UUID.randomUUID(), UUID.randomUUID(), NOW);
        assertThat(employee.name()).isEqualTo("Ana Souza");

        assertThatThrownBy(() -> Employee.create(EmployeeId.generate(), "  ",
                new Email("ana@company.com"), UUID.randomUUID(), UUID.randomUUID(), NOW))
                .isInstanceOf(DomainException.class);
    }

    @Test
    void nome_acima_do_limite_e_rejeitado() {
        var tooLong = "a".repeat(151);

        assertThatThrownBy(() -> Employee.create(EmployeeId.generate(), tooLong,
                new Email("ana@company.com"), UUID.randomUUID(), UUID.randomUUID(), NOW))
                .isInstanceOf(DomainException.class);
    }
}