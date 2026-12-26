# Testverzeichnis – Aufbau, Nutzung & Best Practices

Dieses Verzeichnis enthält alle automatisierten Tests und Testhilfsmittel des Projekts `thesis-javax`. Die Organisation orientiert sich an etablierten Java-Standards und soll Wartbarkeit, Übersichtlichkeit und leichtes Onboarding neuer Teammitglieder sicherstellen.

---

## **Verzeichnisstruktur**

```text
src/test/java/de/hhu/javax/gameofadvistors/
│
├── application/
│   ├── GameOfAdvistorsApplicationTests.java      # Haupt-Applikationstest
│   └── GameOfAdvistorsApplicationTestsWithModifiedOutput.java
│
├── architecture/
│   └── ArchUnitTests.java                        # Architekturregeln mit ArchUnit
│
├── authentification/
│   ├── login/
│   │   └── UserRolesManagerServiceTest.java      # Login- und Rollen-Service Tests
│   ├── register/
│   │   ├── PreaggregateStudentenTest.java        # Registrierungs-Tests für Studenten
│   │   └── UserRegisterManagerServiceTest.java   # Registrierungs-Service Tests
│   └── security/
│       ├── AccessSecurityTests.java              # Zugriffsschutz/Sicherheitstests
│       ├── SecurityConfigManagerTest.java        # Security-Configuration Tests
│       └── security_config/
│           ├── SecurityConfigLoggerBranchesTest.java
│           ├── SecurityConfigLoggerIfTest.java
│           └── SecurityConfigSystemOutTest.java
│
├── boot/
│   ├── DummyControllers.java                     # Test-Hilfsmittel
│   ├── FlowGeneratorTest.java                    # Tests für Flow-Generator
│   ├── InterfaceController.java                  # Test-Hilfsmittel
│   ├── NestedFlowGenerator.java                  # Test-Hilfsmittel
│   └── NoValueMappingControllers.java            # Test-Hilfsmittel
│
├── error/
│   └── ErrorControllerTest.java                  # Error-Controller Tests
│
├── jsoup_html_tests/
│   ├── frontend_tests/
│   │   ├── frontend_element_content_test/
│   │   │   └── login_register/
│   │   │       └── LoginIndexElementsPresenceTests.java
│   │   └── presence_tests/
│   │       └── LoginRegisterFrontendPresenceTests.java
│   └── presence_loader_resources/
│       ├── FrontendPageDocumentGenerator.java    # HTML-Dokumentengenerator
│       └── LoginRegisterFrontendPresenceLoader.java
│
├── test_annotations/
│   ├── ContextBootClassesConfigurator.java       # Kontext-Konfiguration für Tests
│   ├── FrontendTests.java                        # Meta-Annotation für Frontend-Tests
│   ├── ReservedForFuture.java                    # Marker für zukünftige Erweiterungen
│   ├── display_name_repeatable/
│   │   ├── DisplayNameRepeatable.java            # Repeatable DisplayName Annotation
│   │   └── DisplayNames.java                     # Container für mehrere DisplayNames
│   └── example/
│       ├── Example.java                          # Beispiel-Annotation
│       └── ExampleClass.java                     # Beispiel-Testklasse
│
├── tests/
│   ├── AllTestsSuite.java                        # Zentrale Test-Suite
│   ├── TestClassLoggingExtension.java            # JUnit Extension für Logging
│   └── package-info.java                         # Package-Dokumentation
│
├── user_roles/
│   ├── administrator/
│   │   └── AdministratorRoleTest.java            # Administrator-Rollen Tests
│   └── domain_aggregates/
│       ├── professor/
│       │   └── ProfessorAggregatTest.java        # Professor-Aggregat Tests
│       └── student/
│           ├── StudentAggregatTest.java          # Student-Aggregat Tests
│           ├── object_creators/
│           │   └── StudentObjectCreator.java     # Test-Hilfsmittel
│           └── persistence/
│               └── StudentPersistenceTest.java   # Student-Persistenz Tests
│
└── README.md                                     # Diese Dokumentation
```

## Ursprüngliche Verzeichnisstruktur (@deprecated(forRemoval=true))

```
tests/
├── AllTestsSuite.java
├── architecture_tests
│   └── ArchUnitTests.java
├── authentification
│   └── login
│       └── UserRolesManagerServiceTest.java
├── controller_tests
│   └── ErrorControllerTest.java
├── GameOfAdvistorsApplicationTests.java
├── jsoup_html_tests
│   ├── frontend_tests
│   │   ├── frontend_element_content_test
│   │   │   ├── dashboard
│   │   │   └── login_register
│   │   │       └── LoginIndexElementsPresenceTests.java
│   │   └── presence_tests
│   │       └── LoginRegisterFrontendPresenceTests.java
│   └── presence_loader_resources
│       ├── FrontendPageDocumentGenerator.java
│       └── LoginRegisterFrontendPresenceLoader.java
├── README.md
├── security_tests
│   └── AccessSecurityTests.java
├── test_annotations
│   ├── ContextBootClassesConfigurator.java
│   ├── display_name_repeatable
│   │   ├── DisplayNameRepeatable.java
│   │   └── DisplayNames.java
│   ├── example
│   │   ├── Example.java
│   │   └── ExampleClass.java
│   ├── FrontendTests.java
│   └── ReservedForFuture.java
└── TestClassLoggingExtension.java
```

### **Kurzer Überblick zu den Bereichen:**

- **application/**  
  → Tests der Haupt-Applikation und ihres Startverhaltens.

- **architecture/**  
  → Architektur- und Struktur-Tests, z. B. mit ArchUnit, um Architekturregeln zu prüfen.

- **authentification/**  
  → Tests zu Authentifizierung, Autorisierung, Login und Registrierung.
  - **login/** → Login- und Rollen-Management Tests
  - **register/** → Registrierungs-Service Tests
  - **security/** → Sicherheitskonfiguration und Zugriffstests

- **boot/**  
  → Tests für das Boot-Verhalten und Flow-Generatoren der Applikation.

- **error/**  
  → Tests der Error-Controller und Fehlerbehandlung.

- **jsoup_html_tests/**  
  → Tests der Frontend-Komponenten und deren Inhalte mittels JSoup und HTML-bezogener Prüfungen.
  - **frontend_tests/** → Tests für Frontend-Elemente und deren Präsenz
  - **presence_loader_resources/** → Hilfsmittel zum Laden und Generieren von HTML-Dokumenten

- **test_annotations/**  
  → Eigene Annotationen und Hilfsklassen für Tests. Unterverzeichnisse wie `display_name_repeatable/` und `example/` sorgen für Ordnung.

- **tests/**  
  → Zentrale Testsuiten und Test-Extensions wie die `AllTestsSuite` und Logging-Extensions.

- **user_roles/**  
  → Tests für Benutzerrollen und Domain-Aggregate.
  - **administrator/** → Administrator-Rollen Tests
  - **domain_aggregates/** → Tests für Professor- und Student-Aggregate mit Persistenz

## **Dateiarten & Beispiele**

### **Testklassen (Beispiele)**

- **GameOfAdvistorsApplicationTests.java** (`application/`)  
  Testet das Starten der Applikation und grundlegende Kontextprüfungen.

- **ArchUnitTests.java** (`architecture/`)  
  Testet Architekturregeln mit ArchUnit (z.B. Package-Abhängigkeiten, Naming-Konventionen).

- **UserRolesManagerServiceTest.java** (`authentification/login/`)  
  Testet Login- und Rollen-Management Services.

- **UserRegisterManagerServiceTest.java** (`authentification/register/`)  
  Testet die Registrierungs-Services für neue Benutzer.

- **AccessSecurityTests.java** (`authentification/security/`)  
  Testet verschiedene Security-Flows (Redirects nicht authentifizierter Nutzer etc.) via Integration Testing.

- **SecurityConfigManagerTest.java** (`authentification/security/`)  
  Testet die Security-Konfiguration und ihre Manager-Funktionen.

- **FlowGeneratorTest.java** (`boot/`)  
  Testet die Flow-Generator-Komponenten der Applikation.

- **ErrorControllerTest.java** (`error/`)  
  Testet Response und Exception-Handling des ErrorControllers mit sinnvollen Assertions.

- **LoginRegisterFrontendPresenceTests.java** (`jsoup_html_tests/frontend_tests/presence_tests/`)  
  Testet die Präsenz bestimmter Frontend-Elemente auf Login/Register-Seiten.

- **AdministratorRoleTest.java** (`user_roles/administrator/`)  
  Testet die Administrator-Rolle und deren Berechtigungen.

- **StudentAggregatTest.java** (`user_roles/domain_aggregates/student/`)  
  Testet das Student-Domain-Aggregat und seine Funktionen.

- **StudentPersistenceTest.java** (`user_roles/domain_aggregates/student/persistence/`)  
  Testet die Persistenz-Layer für Studenten-Daten.

### **Utilities & Hilfsmittel**

- **FrontendPageDocumentGenerator.java** (`jsoup_html_tests/presence_loader_resources/`)  
  Tool, um HTML-Responses komfortabel in JSoup-Dokumente umzuwandeln.

- **LoginRegisterFrontendPresenceLoader.java** (`jsoup_html_tests/presence_loader_resources/`)  
  Loader für Frontend-Strukturen, speziell für Login/Register-Seiten.

- **StudentObjectCreator.java** (`user_roles/domain_aggregates/student/object_creators/`)  
  Hilfsmittel zur Erstellung von Student-Testobjekten.

- **DummyControllers.java, InterfaceController.java, NoValueMappingControllers.java** (`boot/`)  
  Test-Hilfsmittel für Controller-Tests im Boot-Kontext.

- **NestedFlowGenerator.java** (`boot/`)  
  Hilfsmittel für verschachtelte Flow-Generierung in Tests.

### **Eigene Annotations**

- Dienen dazu, Tests individuell zu konfigurieren oder Meta-Informationen (z. B. Doku oder "reserved for future usage") darzustellen.
- Beispiele: `Example.java`, `ReservedForFuture.java`, `FrontendTests.java`, etc.

### **Suites & Extensions**

- **AllTestsSuite.java** (`tests/`)  
  Ermöglicht das Ausführen aller JUnit-Tests im Projekt als eine Suite.

- **TestClassLoggingExtension.java** (`tests/`)  
  JUnit Extension für erweitertes Logging während der Testausführung.

---

## **Eigene Test-Annotationen (test_annotations/) – Überblick & Dokumentation**

Die im Verzeichnis `test_annotations/` abgelegten Annotationen und zugehörigen Hilfsklassen dienen zur flexiblen, komfortablen und übersichtlichen Konfiguration und Erweiterung von Testfällen. Sie fördern Wiederverwendbarkeit, Lesbarkeit und die Dokumentation von Testzwecken.

### **Wichtige Annotationen & Hilfsklassen**

- **DisplayNameRepeatable**  
  *Pfad:* `test_annotations/display_name_repeatable/DisplayNameRepeatable.java`  
  Macht es möglich, JUnit-Testmethoden mehrfach mit unterschiedlichen Anzeigenamen (`DisplayNames`) auszustatten. Damit können ein und dieselbe Testlogik mit mehreren Namensvarianten und damit besser dokumentiert getestet werden.

- **DisplayNames**  
  *Pfad:* `test_annotations/display_name_repeatable/DisplayNames.java`  
  Hilfsannotation zur Bündelung mehrerer `@DisplayNameRepeatable`-Einträge an einer Testmethode oder -klasse.

- **Example**  
  *Pfad:* `test_annotations/example/Example.java`  
  Ermöglicht es, Beispielinformationen explizit an Testklassen und -methoden zu hinterlegen, um nachvollziehbar zu machen, auf welchen Use-Case bzw. Anwendungsfall sich ein Test bezieht.

- **ExampleClass**  
  *Pfad:* `test_annotations/example/ExampleClass.java`  
  Eine Beispiel-Testklasse, die die Nutzung der `@Example`-Annotation demonstriert.

- **FrontendTests**  
  *Pfad:* `test_annotations/FrontendTests.java`  
  Meta-Annotation, um Tests oder Testklassen als spezifisch für das Frontend oder dessen Komponenten zu kennzeichnen. Dies erleichtert die gezielte Auswahl und das Filtern entsprechender Testfälle, etwa für speziell auf das Frontend ausgerichtete Testruns.

- **ContextBootClassesConfigurator**  
  *Pfad:* `test_annotations/ContextBootClassesConfigurator.java`  
  Klasse zur Konfiguration des Kontext-Bootstrappings für Testumgebungen, v. a. beim Anlegen eigener Annotationen, die Kontextinformationen benötigen.

- **ReservedForFuture**  
  *Pfad:* `test_annotations/ReservedForFuture.java`  
  Markiert Testklassen oder -methoden als für zukünftige Erweiterungen vorgesehen. Dient der Dokumentation und zeigt, dass hier bewusst Platz für künftige Tests oder Features gelassen wurde.

### **Verwendungshinweise**

- Annotationen werden über den entsprechenden Klassennamen mittels `@Annotationname` (bzw. bei mehrfach verwendbaren Annotationen mit `@Repeatable`) direkt über der Testmethode oder Testklasse platziert.
- Sie dienen primär der besseren Lesbarkeit, Dokumentation und Steuerung von Testläufen und helfen dabei, umfangreiche Testlandschaften übersichtlich und wartbar zu gestalten.
- Neue teamweite Testkonventionen können einfach über weitere selbstdefinierte Annotationen abgebildet werden.

Beispiele für die konkrete Anwendung finden sich in den Dateien innerhalb von `test_annotations/example/` und durch die Nutzung in verschiedenen Testklassen, die mit den Annotationen ausgestattet werden.

---

## **Testausführung**

Je nach IDE:

**Kommandozeile:**
```shell
./gradlew test
```

**IDE:**  
Rechtsklick auf eine Testklasse (z. B. `AllTestsSuite.java` oder einzelne Tests) → "Run".

**Tipp:**  
Testsuiten (wie `AllTestsSuite.java` im `tests/`-Verzeichnis) helfen dabei, alle Tests gemeinsam auszuführen oder spezifische Bereiche zu testen.

---

## **Hinweise zur aktuellen Struktur**

Die Teststruktur wurde so organisiert, dass sie die Produktionsstruktur des Projekts widerspiegelt. Tests befinden sich nun in Verzeichnissen, die ihren entsprechenden Produktions-Packages entsprechen:

- Tests für Applikations-Code → `application/`
- Tests für Authentifizierung → `authentification/`
- Tests für Error-Handling → `error/`
- Tests für Boot-Komponenten → `boot/`
- Tests für Benutzerrollen → `user_roles/`

Dies verbessert die Wartbarkeit und macht es einfacher, zugehörige Tests zu finden.