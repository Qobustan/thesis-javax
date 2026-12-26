# Structurizr Integration

## Übersicht

Dieses Projekt verwendet [Structurizr](https://structurizr.com/) zur Dokumentation der Softwarearchitektur als Code. Structurizr implementiert das [C4-Modell](https://c4model.com/) für die Visualisierung von Softwarearchitekturen.

## Was ist Structurizr?

Structurizr ist ein Tool zur Erstellung von Architekturdiagrammen als Code. Es verwendet das C4-Modell, das vier hierarchische Abstraktionsebenen definiert:

1. **System Context** - Zeigt das System im Kontext seiner Umgebung
2. **Container** - Zeigt die High-Level-Bausteine des Systems
3. **Component** - Zeigt die Komponenten innerhalb eines Containers
4. **Code** - Zeigt die Implementierung einer Komponente

## Implementierung in diesem Projekt

Die Architektur ist in der Klasse `StructurizrWorkspace` definiert:

```
src/main/java/de/hhu/javax/gameofadvistors/architecture/StructurizrWorkspace.java
```

### Definierte Ansichten

1. **System Context View** - Zeigt die Benutzer (Student, Professor, Administrator) und externe Systeme (OAuth2, PostgreSQL)
2. **Container View** - Zeigt die Onion-Architektur mit ihren Schichten:
   - Domain Layer
   - Application Layer  
   - Adapter Layer
   - Web Application

## Verwendung

### Workspace generieren und exportieren

Die Architektur kann als PlantUML-Diagramm exportiert werden:

```java
import de.hhu.javax.gameofadvistors.architecture.StructurizrWorkspace;
import de.hhu.javax.gameofadvistors.architecture.StructurizrExporter;

// Workspace erstellen
Workspace workspace = StructurizrWorkspace.create();

// Als PlantUML exportieren
String plantUML = StructurizrExporter.toPlantUML(workspace);
System.out.println(plantUML);
```

Oder direkt über die Kommandozeile:

```bash
./gradlew compileJava
java -cp "build/classes/java/main:$(./gradlew -q printClasspath)" \
  de.hhu.javax.gameofadvistors.architecture.StructurizrExporter
```

### Workspace exportieren

Das Workspace-Objekt kann exportiert werden zu:

- PlantUML (implementiert via `StructurizrExporter`)
- WebSequenceDiagrams
- Mermaid
- JSON

Die Klasse `StructurizrExporter` bietet eine einfache API zum Exportieren:

```java
import de.hhu.javax.gameofadvistors.architecture.StructurizrWorkspace;
import de.hhu.javax.gameofadvistors.architecture.StructurizrExporter;

Workspace workspace = StructurizrWorkspace.create();

// PlantUML exportieren
String plantUML = StructurizrExporter.toPlantUML(workspace);

// Ausgabe auf Konsole
StructurizrExporter.printPlantUML(workspace);
```

Das resultierende PlantUML kann dann auf https://plantuml.com/ visualisiert werden.

## Abhängigkeiten

Die folgenden Structurizr-Abhängigkeiten wurden zu `build.gradle` hinzugefügt:

```gradle
implementation 'com.structurizr:structurizr-core:3.2.1'
implementation 'com.structurizr:structurizr-export:3.2.1'
```

## Architektur-Übersicht

Das System folgt der **Onion/Hexagonal Architecture**:

### Domain Layer (Kern)
- Enthält die Geschäftslogik und Domain-Entitäten
- Package: `de.hhu.javax.gameofadvistors.domain`
- Beispiele: `Student`, `Professor`, `Administrator`

### Application Layer
- Enthält die Anwendungsdienste und Use Cases
- Package: `de.hhu.javax.gameofadvistors.application`
- Beispiele: `StudentApplicationService`, `ProfessorApplicationService`

### Adapter Layer
- **Input Adapters (Driving)**: Web Controllers
  - Package: `de.hhu.javax.gameofadvistors.adapter.in.web`
  - Beispiele: `StudentController`, `ProfessorController`
  
- **Output Adapters (Driven)**: Persistenz-Implementierungen
  - Package: `de.hhu.javax.gameofadvistors.adapter.out.persistence`
  - Beispiele: `StudentRepositoryAdapter`, `ProfessorRepositoryAdapter`

## Weitere Informationen

- [Structurizr Dokumentation](https://docs.structurizr.com/)
- [C4 Model](https://c4model.com/)
- [Onion Architecture](../architecture_overview/ONION_ARCHITECTURE.md)
