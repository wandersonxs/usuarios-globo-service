package br.com.globo.sa.usuarios.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.library.Architectures.layeredArchitecture;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(
        packages = "br.com.globo.sa.usuarios",
        importOptions = ImportOption.DoNotIncludeTests.class
)
class HexagonalTest {

    @ArchTest
    static final ArchRule arquitetura_hexagonal =
            layeredArchitecture()
                    .consideringOnlyDependenciesInLayers()
                    .layer("Domain").definedBy("..internal.domain..")
                    .layer("UseCases").definedBy("..internal.interactors..")
                    .layer("Ports").definedBy("..internal.repositories..")
                    .layer("InternalExceptions").definedBy("..internal.exceptions..")
                    .layer("TransportLayers").definedBy("..adapter.transportlayers..")
                    .layer("Datasources").definedBy("..adapter.datasources..")
                    .layer("Configs").definedBy("..configs..")

                    // regras (hexagonal)
                    .whereLayer("UseCases").mayOnlyAccessLayers("Domain", "Ports", "InternalExceptions")
                    .whereLayer("Ports").mayOnlyBeAccessedByLayers("UseCases", "Datasources", "Configs")
                    .whereLayer("TransportLayers").mayOnlyAccessLayers("UseCases", "Domain", "InternalExceptions")
                    .whereLayer("Datasources").mayOnlyAccessLayers("Ports", "Domain", "InternalExceptions")
                    .whereLayer("Configs").mayOnlyAccessLayers(
                            "UseCases", "Ports", "Domain", "InternalExceptions",
                            "TransportLayers", "Datasources"
                    );

    @ArchTest
    static final ArchRule usecases_nao_dependem_de_adapters_ou_configs =
            noClasses()
                    .that().resideInAPackage("..internal.interactors..")
                    .should().dependOnClassesThat().resideInAnyPackage("..adapter..", "..configs..");
}