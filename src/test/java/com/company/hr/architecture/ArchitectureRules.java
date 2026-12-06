package com.company.hr.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.methods;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import java.util.List;
import java.util.stream.Stream;

import org.springframework.transaction.annotation.Transactional;

import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.CompositeArchRule;

/**
 * Regras ArchUnit reutilizáveis. Ficam fora do {@code ArchitectureTest} para poderem ser provadas
 * (ver {@code ArchitectureRulesTest}) contra classes de exemplo que as violam de propósito.
 */
final class ArchitectureRules {

    private ArchitectureRules() {
    }

    /** Classes anotadas com {@code @Transactional} só podem estar nos pacotes indicados. */
    static ArchRule transactionalClassesOnlyIn(String... packages) {
        return classes().that().areAnnotatedWith(Transactional.class)
                .should().resideInAnyPackage(packages)
                .as("Classes anotadas com @Transactional ficam apenas em " + String.join(", ", packages))
                .allowEmptyShould(true);
    }

    /** Métodos anotados com {@code @Transactional} só podem estar em classes dos pacotes indicados. */
    static ArchRule transactionalMethodsOnlyIn(String... packages) {
        return methods().that().areAnnotatedWith(Transactional.class)
                .should().beDeclaredInClassesThat().resideInAnyPackage(packages)
                .as("Métodos anotados com @Transactional ficam apenas em " + String.join(", ", packages))
                .allowEmptyShould(true);
    }

    /**
     * Módulos só se enxergam pelo {@code domain} (portas e ids tipados, como diz a skill hexagonal-module):
     * um módulo nunca depende de application, infrastructure ou interfaces de outro.
     */
    static ArchRule modulesShareOnlyDomain(String basePackage, List<String> modules) {
        ArchRule composite = null;
        for (String module : modules) {
            String[] forbidden = modules.stream()
                    .filter(other -> !other.equals(module))
                    .flatMap(other -> Stream.of("application", "infrastructure", "interfaces")
                            .map(layer -> basePackage + "." + other + "." + layer + ".."))
                    .toArray(String[]::new);
            ArchRule rule = noClasses().that().resideInAPackage(basePackage + "." + module + "..")
                    .should().dependOnClassesThat().resideInAnyPackage(forbidden)
                    .allowEmptyShould(true);
            composite = composite == null ? rule : CompositeArchRule.of(composite).and(rule);
        }
        return composite.as("Módulos " + modules + " só dependem uns dos outros via domain");
    }
}
