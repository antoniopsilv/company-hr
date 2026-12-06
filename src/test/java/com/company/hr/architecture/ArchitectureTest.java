package com.company.hr.architecture;


import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import java.util.List;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "com.company.hr", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {
	
    @ArchTest
    static final ArchRule domain_nao_depende_de_frameworks =
        noClasses().that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                "org.springframework..",
                "jakarta.persistence..",
                "org.apache.kafka..",
                "com.fasterxml.jackson..");

    @ArchTest
    static final ArchRule camadas_respeitam_dependencias =
        layeredArchitecture().consideringOnlyDependenciesInLayers().withOptionalLayers(true)
            .layer("Domain").definedBy("..domain..")
            .layer("Application").definedBy("..application..")
            .layer("Infrastructure").definedBy("..infrastructure..")
            .layer("Interfaces").definedBy("..interfaces..")
            .whereLayer("Interfaces").mayNotBeAccessedByAnyLayer()
            .whereLayer("Infrastructure").mayNotBeAccessedByAnyLayer()
            .whereLayer("Application").mayOnlyBeAccessedByLayers("Interfaces", "Infrastructure")
            .whereLayer("Domain").mayOnlyBeAccessedByLayers("Application", "Infrastructure", "Interfaces");
    
    
    @ArchTest
    static final ArchRule application_nao_depende_de_interfaces =
        noClasses().that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAPackage("..interfaces..")
            .allowEmptyShould(true); 

    @ArchTest
    static final ArchRule modulos_compartilham_apenas_dominio =
        ArchitectureRules.modulesShareOnlyDomain("com.company.hr", List.of("employee", "department", "position"));

    /** Exceção documentada: transações técnicas do outbox (publicador MANDATORY e ciclo do relay). */
    private static final String OUTBOX_TECHNICAL = "..infrastructure.outbox..";

    @ArchTest
    static final ArchRule transactional_em_classes_somente_em_application =
        ArchitectureRules.transactionalClassesOnlyIn("..application..", OUTBOX_TECHNICAL);

    @ArchTest
    static final ArchRule transactional_em_metodos_somente_em_application =
        ArchitectureRules.transactionalMethodsOnlyIn("..application..", OUTBOX_TECHNICAL);
}