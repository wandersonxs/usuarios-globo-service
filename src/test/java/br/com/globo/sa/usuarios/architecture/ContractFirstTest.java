package br.com.globo.sa.usuarios.architecture;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ImportOption.DoNotIncludeTests;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;

@AnalyzeClasses(packages = "br.com.globo.sa.usuarios", importOptions = DoNotIncludeTests.class)
public class ContractFirstTest {

    private static final String RESOURCES_IMPL = "..adapter.transportlayers.restapi.resources.impl..";
    private static final String RESOURCES_SPEC = "..adapter.transportlayers.restapi.resources.spec..";

    @ArchTest
    static final ArchRule implementsSpecValidator =
            classes()
                    .that().arePublic()
                    .and().resideInAPackage(RESOURCES_IMPL)
                    .should(implementAtLeastOneInterfaceFromSpecPackage())
                    .as("Deve implementar uma interface em adapter.transportlayers.restapi.resources.spec (contrato OpenAPI)");

    @ArchTest
    static final ArchRule resourceNameValidator =
            classes()
                    .that().resideInAPackage(RESOURCES_IMPL)
                    .should().haveSimpleNameEndingWith("Resource")
                    .as("Nome da classe deve terminar com o sufixo 'Resource'");

    @ArchTest
    static final ArchRule specNameValidator =
            classes()
                    .that().areInterfaces()
                    .and().resideInAPackage(RESOURCES_SPEC)
                    .should().haveSimpleNameEndingWith("ResourceSpec")
                    .as("Nome da interface deve terminar com o sufixo 'ResourceSpec'");


    private static ArchCondition<JavaClass> implementAtLeastOneInterfaceFromSpecPackage() {
        return new ArchCondition<>("implement at least one interface from spec package") {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                boolean ok = item.getRawInterfaces().stream()
                        .map(JavaClass::getPackageName)
                        .anyMatch(pkg -> pkg.contains("adapter.transportlayers.restapi.resources.spec"));

                if (!ok) {
                    events.add(SimpleConditionEvent.violated(
                            item,
                            item.getName() + " should implement an interface in ..adapter.transportlayers.restapi.resources.spec.."
                    ));
                }
            }
        };
    }

    private static ArchCondition<JavaClass> haveAnyAnnotationWithSimpleNamePrefix(String prefix) {
        return new ArchCondition<>("have @" + prefix + "{version} annotation") {
            @Override
            public void check(JavaClass item, ConditionEvents events) {
                boolean ok = item.getAnnotations().stream()
                        .map(a -> a.getRawType().getSimpleName())
                        .anyMatch(name -> name.startsWith(prefix));

                if (!ok) {
                    events.add(SimpleConditionEvent.violated(
                            item,
                            item.getName() + " should have @" + prefix + "{version} annotation"
                    ));
                }
            }
        };
    }
}