package com.jjeanjacques.digibank.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;
import static com.tngtech.archunit.library.freeze.FreezingArchRule.freeze;

/**
 * Versão executável de harness/rules/architecture.md e harness/rules/payments.md.
 * Roda junto com `mvn test`, então vale para o CI e para o hook de Stop sem configuração extra.
 */
@AnalyzeClasses(packages = "com.jjeanjacques.digibank", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domain_has_no_framework_or_adapter_dependencies =
            noClasses().that().resideInAPackage("..domain..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "org.springframework..", "jakarta..", "..adapter..", "..infrastructure..");

    @ArchTest
    static final ArchRule rest_layer_does_not_touch_persistence =
            noClasses().that().resideInAPackage("..adapter.input.rest..")
                    .should().dependOnClassesThat().resideInAnyPackage(
                            "..adapter.repository..", "..adapter.entity..",
                            "..adapter.input.mysql..", "..adapter.output.mysql..");

    @ArchTest
    static final ArchRule controllers_are_not_transactional =
            noClasses().that().resideInAPackage("..adapter.input.rest..")
                    .should().beAnnotatedWith("org.springframework.transaction.annotation.Transactional");

    @ArchTest
    static final ArchRule money_is_never_floating_point =
            noFields().that().haveNameMatching("(?i).*(value|amount|price|balance).*")
                    .should().haveRawType(double.class).orShould().haveRawType(float.class)
                    .orShould().haveRawType(Double.class).orShould().haveRawType(Float.class);

    /**
     * O código atual já tem o ciclo adapter <-> infrastructure (ConvertPayment).
     * freeze() registra o existente em archunit_store e falha apenas para ciclos NOVOS.
     */
    @ArchTest
    static final ArchRule no_new_cycles_between_top_level_packages =
            freeze(slices().matching("com.jjeanjacques.digibank.(*)..").should().beFreeOfCycles());
}
