package com.company.hr.architecture;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;

/**
 * Prova que as regras do {@link ArchitectureRules} de fato DETECTAM violações (e não passam em vazio),
 * usando classes de exemplo em {@code architecture.fixtures}. Guardrail do guardrail (NFR-01).
 */
class ArchitectureRulesTest {

    private static final String FIXTURES = "com.company.hr.architecture.fixtures";
    private static final List<String> MODULES = List.of("employee", "department");

    private final JavaClasses violations = new ClassFileImporter().importPackages(FIXTURES + ".violations");
    private final JavaClasses compliant = new ClassFileImporter().importPackages(FIXTURES + ".compliant");

    @Test
    @DisplayName("NFR-01: Given @Transactional em classe de interfaces, When a regra roda, Then a violação é detectada")
    void detectsTransactionalClassOutsideApplication() {
        assertThatThrownBy(() -> ArchitectureRules.transactionalClassesOnlyIn("..application..").check(violations))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("TransactionalController");
    }

    @Test
    @DisplayName("NFR-01: Given @Transactional em método de interfaces, When a regra roda, Then a violação é detectada")
    void detectsTransactionalMethodOutsideApplication() {
        assertThatThrownBy(() -> ArchitectureRules.transactionalMethodsOnlyIn("..application..").check(violations))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("TransactionalController.handle");
    }

    @Test
    @DisplayName("NFR-01: Given pacote permitido explicitamente, When a regra roda, Then a exceção documentada passa e o resto continua barrado")
    void allowedPackageIsTheOnlyException() {
        assertThatThrownBy(() -> ArchitectureRules
                .transactionalClassesOnlyIn("..application..", "..infrastructure.outbox..").check(violations))
                .isInstanceOf(AssertionError.class);
    }

    @Test
    @DisplayName("NFR-01: Given módulo dependendo da infrastructure de outro, When a regra de módulos roda, Then a violação é detectada")
    void detectsCrossModuleInfrastructureDependency() {
        assertThatThrownBy(() -> ArchitectureRules.modulesShareOnlyDomain(FIXTURES + ".violations", MODULES).check(violations))
                .isInstanceOf(AssertionError.class)
                .hasMessageContaining("UsesOtherModuleInfrastructure");
    }

    @Test
    @DisplayName("NFR-01: Given código em conformidade, When as regras rodam, Then passam (controle positivo)")
    void compliantCodePasses() {
        assertThatCode(() -> {
            ArchitectureRules.transactionalClassesOnlyIn("..application..").check(compliant);
            ArchitectureRules.transactionalMethodsOnlyIn("..application..").check(compliant);
            ArchitectureRules.modulesShareOnlyDomain(FIXTURES + ".compliant", MODULES).check(compliant);
        }).doesNotThrowAnyException();
    }
}
