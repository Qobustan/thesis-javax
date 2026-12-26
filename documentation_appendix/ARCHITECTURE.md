# 🧅 Architektur-Übersicht: thesis-javax

Diese Datei bietet eine visuelle Übersicht über die **Onion-Architektur** des Projekts.

## Architektur-Prinzipien

1. **Abhängigkeiten zeigen nach innen** – Der Domain-Kern hat keine Framework-Abhängigkeiten
2. **Dependency Inversion** – Application Layer definiert Interfaces, Adapter implementieren sie
3. **Spring Data JDBC** – Explizite Persistenz ohne JPA-Magie
4. **Aggregate Roots** – Werden immer komplett geladen/gespeichert

---

## Schichten-Übersicht

```mermaid
graph TB
    subgraph "🟢 Adapter Layer (außen)"
        subgraph "adapter/in/web"
            WEB[Controller<br>StudentController<br>AdminController<br>LoginController]
        end
        subgraph "adapter/out/persistence"
            PERSISTENCE[Repository Impl<br>Spring Data JDBC<br>Entity Mapping]
        end
    end
    
    subgraph "🔵 Application Layer"
        subgraph "application/service"
            SERVICE[Application Services<br>StudentApplicationService<br>UserRolesService]
        end
        subgraph "application/ports/out"
            PORTS[Repository Interfaces<br>StudentRepository<br>AdminRepository]
        end
    end
    
    subgraph "🟡 Domain Layer (Kern)"
        subgraph "domain/model"
            DOMAIN[Entities &amp; Value Objects<br>Student, Professor, Admin<br>Name, Tag, CompletedCourse]
        end
    end
    
    WEB --> SERVICE
    SERVICE --> PORTS
    SERVICE --> DOMAIN
    PORTS -.->|implements| PERSISTENCE
    PERSISTENCE --> DOMAIN
    
    style DOMAIN fill:#fff3cd,stroke:#856404
    style SERVICE fill:#cce5ff,stroke:#004085
    style PORTS fill:#cce5ff,stroke:#004085
    style WEB fill:#d4edda,stroke:#155724
    style PERSISTENCE fill:#d4edda,stroke:#155724
```

---

## Request-Flow: Student laden

```mermaid
sequenceDiagram
    participant B as 🌐 Browser
    participant C as 📥 Controller
    participant S as ⚙️ Service
    participant R as 📋 Repository (Interface)
    participant I as 💾 RepositoryImpl
    participant DB as 🗄️ Database

    B->>C: GET /profiles/profilseite_student
    C->>S: loadStudent(id)
    S->>R: findById(id)
    R->>I: findById(id)
    I->>DB: SELECT * FROM student
    DB-->>I: ResultSet
    I-->>R: Student (Domain)
    R-->>S: Student
    S-->>C: Student
    C-->>B: HTML (Thymeleaf)
```

---

## Paketstruktur

```
de.hhu.javax.gameofadvistors/
│
├── 🟡 domain/                    # KERN - Keine Spring-Annotationen!
│   └── model/
│       ├── student/
│       │   ├── Student.java      # Aggregate Root
│       │   ├── Name.java         # Value Object  
│       │   ├── CompletedCourse.java
│       │   └── Tag.java
│       ├── professor/
│       │   └── Professor.java
│       └── administrator/
│           └── Administrator.java
│
├── 🔵 application/               # Use Cases
│   ├── ports/out/                # Repository-Interfaces
│   │   └── StudentRepository.java
│   └── service/
│       └── StudentApplicationService.java
│
├── 🟢 adapter/                   # Framework-Code
│   ├── in/web/                   # Controller
│   │   └── StudentController.java
│   └── out/persistence/          # Spring Data JDBC
│       └── StudentRepositoryImpl.java
│
├── ⚙️ config/                    # Spring-Konfiguration
│   └── SecurityConfig.java
│
└── 📦 shared/                    # Geteilte Ressourcen
    └── annotations/
```

---

## Aggregate: Student

```mermaid
classDiagram
    class Student {
        -Long id
        -Name name
        -Set~CompletedCourse~ completedCourses
        -Set~Tag~ interests
        +addCourse(course)
        +hasInterest(tagName)
    }
    
    class Name {
        -String firstName
        -String lastName
        +getFullName() String
    }
    
    class CompletedCourse {
        -String courseName
        -String grade
    }
    
    class Tag {
        -String name
    }
    
    Student *-- Name : contains
    Student *-- CompletedCourse : contains many
    Student *-- Tag : contains many
```

**Wichtig:** `Student` ist die **Aggregate Root**. Alle enthaltenen Objekte (`Name`, `CompletedCourse`, `Tag`) werden zusammen mit dem Student geladen und gespeichert.

---

## Warum Onion Architecture?

### ✅ Vorteile

- **Testbarkeit**: Domain-Logik kann ohne Framework getestet werden
- **Flexibilität**: Austausch von Frameworks (z.B. Web-Framework) ohne Domain-Änderungen
- **Klare Grenzen**: Jede Schicht hat eine klar definierte Verantwortung
- **Wartbarkeit**: Änderungen in einer Schicht beeinflussen andere nicht

### 🔄 Dependency Inversion Principle

```
Application Layer definiert:    interface StudentRepository
Adapter Layer implementiert:     class StudentRepositoryImpl implements StudentRepository
```

Die Abhängigkeit zeigt von außen (Adapter) nach innen (Application), nicht umgekehrt!

---

## Spring Data JDBC vs. JPA

| Aspekt | Spring Data JDBC | JPA/Hibernate |
|--------|------------------|---------------|
| **Lazy Loading** | ❌ Nein – alles wird explizit geladen | ✅ Ja – automatisch |
| **Proxies** | ❌ Keine | ✅ Ja – für Lazy Loading |
| **Aggregate Loading** | ✅ Immer komplett | ⚠️ Manuell steuern |
| **Komplexität** | 🟢 Einfach | 🟡 Komplex |
| **Kontrolle** | 🟢 Volle Kontrolle über SQL | 🟡 Abstraktion |
| **DDD-Support** | ✅ Exzellent | ⚠️ Eingeschränkt |

---

## Weitere Ressourcen

- [arc42 Projektdokumentation](src/main/resources/static/dokumentation/projektdokumentation_arc42.html)
- [Jeffrey Palermo - The Onion Architecture](https://jeffreypalermo.com/2008/07/the-onion-architecture-part-1/)
- [Spring Data JDBC - Reference Documentation](https://spring.io/projects/spring-data-jdbc)
- [Repository auf GitHub](https://github.com/hhu-propra2-ws25/thesis-javax)
