package com.coloredsekai.dashboard;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "com.coloredsekai.dashboard", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domainDependsOnNothingElseOfTheProject = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage("..application..", "..infrastructure..");

    @ArchTest
    static final ArchRule domainIsFrameworkFree = noClasses()
            .that().resideInAPackage("..domain..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta..", "io.swagger..");

    @ArchTest
    static final ArchRule applicationDoesNotKnowInfrastructure = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure..");

    @ArchTest
    static final ArchRule applicationIsFrameworkFree = noClasses()
            .that().resideInAPackage("..application..")
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework..", "jakarta..", "io.swagger..");

    @ArchTest
    static final ArchRule webAdaptersDoNotUsePersistenceAdapters = noClasses()
            .that().resideInAPackage("..infrastructure.in..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure.out..");

    @ArchTest
    static final ArchRule persistenceAdaptersDoNotUseWebAdapters = noClasses()
            .that().resideInAPackage("..infrastructure.out..")
            .should().dependOnClassesThat().resideInAPackage("..infrastructure.in..");

    @ArchTest
    static final ArchRule servicesAreOnlyReachedThroughPorts = noClasses()
            .that().resideInAPackage("..infrastructure.in..")
            .should().dependOnClassesThat().resideInAPackage("..application.service..");
}
