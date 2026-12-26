package de.hhu.javax.gameofadvistors.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.Architectures.onionArchitecture;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.library.dependencies.Slice;
import de.hhu.javax.gameofadvistors.general_annotations_production.ForIDE;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMemberObjectInterface;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateRoot;
import de.hhu.javax.gameofadvistors.test_annotations.display_name.DisplayNameField;
import org.springframework.stereotype.Controller;

@AnalyzeClasses(
    packages = "de.hhu.javax.gameofadvistors",
    importOptions = ImportOption.DoNotIncludeTests.class)

/*
 * Klar, das sind Tests, die Variablen sollen nicht anderweitig benutzt werden; aber die IDE erkennt das nicht immer...
 */
@SuppressWarnings("unused")
@ForIDE(onlyForThat = false)
public final class ArchUnitTests {

  // Nur Controller selbst dürfen Controller importieren, damit die UI-Schicht komplett isoliert
  // bleibt
  // (Anmerkung: Das ist die weniger "strenge" Variante)
  @ArchTest
  @DisplayNameField(
      "Nur Controller selbst dürfen Controller importieren, damit die UI-Schicht komplett isoliert bleibt")
  static final ArchRule onlyControllerMayAccessController =
      noClasses()
          .that()
          .areNotAnnotatedWith(Controller.class)
          .should()
          .accessClassesThat()
          .areAnnotatedWith(Controller.class);

  @ArchTest
  @DisplayNameField("Aggregate sollen nur über die Aggregatwurzel zugegriffen werden")
  static final ArchRule aggregatesShouldOnlyGetAccessedViaAggregateRoot =
      noClasses()
          .that()
          .areNotAnnotatedWith(AggregateRoot.class)
          .and()
          .areNotAnnotatedWith(AggregateMember.class)
          .and()
          .haveSimpleNameNotEndingWith("Test")
          .should()
          .accessClassesThat()
          .areAnnotatedWith(AggregateMember.class);

  @ArchTest
  @DisplayNameField("Nur die Aggregatwurzel soll öffentlich zugänglich sein")
  static final ArchRule onlyAggregateRootsArePublic =
      classes()
          .that()
          .areNotAnnotatedWith(AggregateRoot.class)
          .and()
          .areNotAnnotatedWith(AggregateMemberObjectInterface.class)
          .and()
          .resideInAPackage("..domain..")
          .should()
          .notBePublic()
          .because("Aggregate-Implementierung soll verborgen sein");

  @ArchTest
  @DisplayNameField("Aggregate sollen ausschließlich über eine einzige Aggregatwurzel verfügen")
  static final ArchRule aggregatesShouldOnlyHaveOneRoot =
      slices().matching("..domain.model.(*)..").should(haveExactlyOneAggregateRoot());

  @DisplayNameField("Regel die abprüft, ob ein Aggregat wirklich nur eine einzige Wurzel hat")
  static ArchCondition<Slice> haveExactlyOneAggregateRoot() {
    return new ArchCondition<>("have exactly one AggregateRoot") {
      @Override
      public void check(Slice slice, ConditionEvents events) {
        long count = slice.stream().filter(c -> c.isAnnotatedWith(AggregateRoot.class)).count();
        if (count != 1) {
          events.add(
              SimpleConditionEvent.violated(
                  slice, "Expected exactly one @AggregateRoot but was " + count));
        }
      }
    };
  }

  @ArchTest
  @DisplayNameField("Teste ob die vorgegebene Onion-Architektur auch wirklich eingehalten wird")
  static final ArchRule onionArchitectureIsFulfilled =
      onionArchitecture()
          .domainModels("..domain.model..")
          .applicationServices("..application..")
          .adapter("in", "..adapter.in..")
          .adapter("out", "..adapter.out..")
          .adapter("security", "..authentification..")
          .adapter("config", "..config..")
          .withOptionalLayers(true);

  @ArchTest
  @DisplayNameField("Domänenschicht sollte keine Abhängigkeiten zur Infrastruktur haben")
  static final ArchRule domainShouldNotDependOnInfrastructure =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("..adapter..", "..config..", "..authentification..", "..boot..");

  @ArchTest
  @DisplayNameField("Domänenschicht sollte keine Spring-Abhängigkeiten haben")
  static final ArchRule domainShouldNotDependOnSpring =
      noClasses()
          .that()
          .resideInAPackage("..domain..")
          .should()
          .dependOnClassesThat()
          .resideInAnyPackage("org.springframework..");

  @ArchTest
  @DisplayNameField("Keine zyklischen Abhängigkeiten zwischen Paketen")
  static final ArchRule noPackageCycles =
      slices()
          .matching("de.hhu.javax.gameofadvistors.(*)..")
          .namingSlices("$1")
          .should()
          .beFreeOfCycles()
          .ignoreDependency(
              "de.hhu.javax.gameofadvistors.boot..",
              "de.hhu.javax.gameofadvistors.test_annotations..")
          .ignoreDependency(
              "de.hhu.javax.gameofadvistors.test_annotations..",
              "de.hhu.javax.gameofadvistors.boot..");

  @ArchTest
  @DisplayNameField("Repository-Implementierungen sollten nur in der Adapter-Out-Schicht sein")
  static final ArchRule repositoryAdaptersShouldBeInAdapterOut =
      classes()
          .that()
          .haveSimpleNameEndingWith("RepositoryAdapter")
          .or()
          .haveSimpleNameEndingWith("JdbcRepository")
          .should()
          .resideInAPackage("..adapter.out..");
}
