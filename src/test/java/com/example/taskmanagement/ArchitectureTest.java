package com.example.taskmanagement;

import static com.tngtech.archunit.base.DescribedPredicate.alwaysTrue;
import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** 4 層とモジュールの依存関係のルール。モジュールを追加しても変更は要らない。 */
@AnalyzeClasses(packagesOf = TaskManagementApplication.class, importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    private static final String ROOT = "com.example.taskmanagement";
    /** openapi.yaml から生成されたコード。 */
    private static final String GENERATED_API = ROOT + ".api..";
    private static final String COMMON = ROOT + ".common..";

    private static final String PRESENTATION = ROOT + ".*.presentation..";
    private static final String APPLICATION = ROOT + ".*.application..";
    private static final String DOMAIN = ROOT + ".*.domain..";
    private static final String INFRASTRUCTURE = ROOT + ".*.infrastructure..";

    @ArchTest
    static final ArchRule 層の依存の向きを守る = layeredArchitecture()
            .consideringOnlyDependenciesInLayers()
            .layer("presentation").definedBy(PRESENTATION)
            .layer("application").definedBy(APPLICATION)
            .layer("domain").definedBy(DOMAIN)
            .layer("infrastructure").definedBy(INFRASTRUCTURE)
            .whereLayer("presentation").mayNotBeAccessedByAnyLayer()
            .whereLayer("application").mayOnlyBeAccessedByLayers("presentation")
            .whereLayer("infrastructure").mayNotBeAccessedByAnyLayer();

    @ArchTest
    static final ArchRule すべてのクラスはいずれかの層に置く = classes()
            .that().resideOutsideOfPackages(ROOT, GENERATED_API)
            .should().resideInAnyPackage(PRESENTATION, APPLICATION, DOMAIN, INFRASTRUCTURE);

    @ArchTest
    static final ArchRule domainはフレームワークに依存しない = classes()
            .that().resideInAPackage(DOMAIN)
            .should().onlyDependOnClassesThat().resideInAnyPackage(DOMAIN, "java..");

    @ArchTest
    static final ArchRule applicationはWebやDBの技術に依存しない = noClasses()
            .that().resideInAPackage(APPLICATION)
            .should().dependOnClassesThat().resideInAnyPackage(
                    "org.springframework.web..",
                    "org.springframework.http..",
                    "org.springframework.jdbc..",
                    "jakarta.servlet..",
                    "java.sql..",
                    "javax.sql..");

    @ArchTest
    static final ArchRule 生成されたAPIのコードはpresentationだけが使う = noClasses()
            .that().resideOutsideOfPackages(PRESENTATION, GENERATED_API)
            .should().dependOnClassesThat().resideInAPackage(GENERATED_API);

    @ArchTest
    static final ArchRule 他のモジュールはapplicationだけを使える = slices()
            .matching(ROOT + ".(*)..")
            .should().notDependOnEachOther()
            .ignoreDependency(alwaysTrue(), resideInAnyPackage(GENERATED_API, COMMON, APPLICATION));

    @ArchTest
    static final ArchRule モジュール間で依存を循環させない = slices()
            .matching(ROOT + ".(*)..")
            .should().beFreeOfCycles();

    @ArchTest
    static final ArchRule commonは個別のモジュールに依存しない = classes()
            .that().resideInAPackage(COMMON)
            .should().onlyDependOnClassesThat(
                    resideInAnyPackage(COMMON, GENERATED_API)
                            .or(not(resideInAnyPackage(ROOT + ".."))));
}
