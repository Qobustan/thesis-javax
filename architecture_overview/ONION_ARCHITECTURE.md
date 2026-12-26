# Onion Architecture - Game of Advisors Application

## Architecture Overview

This document describes the implementation of the Onion Architecture (also known as Hexagonal Architecture or Ports & Adapters) in the Game of Advisors application.

## Layer Diagram

```
┌─────────────────────────────────────────────────────────────────────────────┐
│                            ADAPTER LAYER                                     │
│                    (Infrastructure & Frameworks)                             │
│                                                                              │
│  ┌──────────────────────────────────┐  ┌──────────────────────────────────┐│
│  │       INPUT ADAPTERS             │  │      OUTPUT ADAPTERS             ││
│  │     (Driving Adapters)           │  │     (Driven Adapters)            ││
│  │                                  │  │                                  ││
│  │  Package:                        │  │  Package:                        ││
│  │  adapter.in.web                  │  │  adapter.out.persistence         ││
│  │                                  │  │                                  ││
│  │  ┌────────────────────────────┐  │  │  ┌────────────────────────────┐ ││
│  │  │ Controllers:               │  │  │  │ Persistence Layer:         │ ││
│  │  │ • LoginController          │  │  │  │ • StudentEntity            │ ││
│  │  │ • LoginManagerController   │  │  │  │ • StudentJdbcRepository    │ ││
│  │  │ • StudentController        │  │  │  │ • StudentMapper            │ ││
│  │  │ • ProfessorController      │  │  │  │ • StudentRepositoryAdapter │ ││
│  │  │ • AdminController          │  │  │  │                            │ ││
│  │  │ • ErrorController          │  │  │  │ • ProfessorEntity          │ ││
│  │  │ • UnknownController        │  │  │  │ • ProfessorJdbcRepository  │ ││
│  │  │                            │  │  │  │ • ProfessorMapper          │ ││
│  │  │ DTOs:                      │  │  │  │ • ProfessorRepositoryAdapt.│ ││
│  │  │ • StudentRegistrationDto   │  │  │  │                            │ ││
│  │  │   (in adapter.in.web.dto)  │  │  │  │ • AdministratorRepository  │ ││
│  │  │                            │  │  │  │   Adapter (config-based)   │ ││
│  │  │                            │  │  │  │                            │ ││
│  │  │                            │  │  │  │ Implements:                │ ││
│  │  │                            │  │  │  │ • Repository ports         │ ││
│  │  └────────────────────────────┘  │  │  └────────────────────────────┘ ││
│  │                                  │  │                                  ││
│  │  Framework: Spring MVC           │  │  Framework: Spring Data JDBC    ││
│  │  Annotations: @Controller        │  │  Annotations: @Repository       ││
│  └──────────────┬───────────────────┘  └────────────▲─────────────────────┘│
│                 │                                    │                      │
└─────────────────┼────────────────────────────────────┼──────────────────────┘
                  │                                    │
                  │  Depends on                        │  Implements
                  │  (Uses)                            │
                  ▼                                    │
┌─────────────────────────────────────────────────────────────────────────────┐
│                         APPLICATION LAYER                                    │
│                        (Use Cases / Services)                                │
│                                                                              │
│  Package: application                                                        │
│                                                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐   │
│  │ Application Services:                                                │   │
│  │ • StudentApplicationService                                          │   │
│  │ • ProfessorApplicationService                                        │   │
│  │ • AdministratorApplicationService                                    │   │
│  │ • UserRolesApplicationService                                        │   │
│  │                                                                      │   │
│  │ Package: application.service                                        │   │
│  └──────────────────────────────────────────────────────────────────────┘   │
│                                                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐   │
│  │ Port Interfaces (Output Ports / Driven Ports):                      │   │
│  │ • StudentRepository                                                  │   │
│  │   - save(Student): Student                                          │   │
│  │   - findById(Long): Optional<Student>                               │   │
│  │   - existsById(Long): boolean                                       │   │
│  │   - deleteById(Long): void                                          │   │
│  │                                                                      │   │
│  │ • ProfessorRepository                                                │   │
│  │   - save(Professor): Professor                                      │   │
│  │   - findById(Long): Optional<Professor>                             │   │
│  │   - existsById(Long): boolean                                       │   │
│  │   - deleteById(Long): void                                          │   │
│  │                                                                      │   │
│  │ • AdministratorRepository                                            │   │
│  │   - getAdministratoren(): Map<String, AdministratorView>            │   │
│  │   - findByKey(String): Optional<AdministratorView>                  │   │
│  │   - findByLogin(String): Optional<AdministratorView>                │   │
│  │   - findById(long): Optional<AdministratorView>                     │   │
│  │   - existiertMitLogin(String): boolean                              │   │
│  │   - existiertMitId(long): boolean                                   │   │
│  │                                                                      │   │
│  │ Package: application.ports.out                                      │   │
│  └──────────────────────────────────────────────────────────────────────┘   │
│                                                                              │
│                                 │                                            │
│                                 │  Uses                                      │
│                                 ▼                                            │
└─────────────────────────────────────────────────────────────────────────────┘
                                  │
                                  │
┌─────────────────────────────────▼───────────────────────────────────────────┐
│                            DOMAIN LAYER                                      │
│                      (Business Logic / Entities)                             │
│                                                                              │
│  Package: domain.model                                                       │
│                                                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐   │
│  │ Student Aggregate:                                                   │   │
│  │ • Student (Entity)                                                   │   │
│  │   - id: Long                                                         │   │
│  │   - name: Name                                                       │   │
│  │   - completedCourses: Set<CompletedCourse>                          │   │
│  │   - interests: Set<Tag>/Interests                                   │   │
│  │                                                                      │   │
│  │ Value Objects:                                                       │   │
│  │ • Name (firstName, lastName)                                        │   │
│  │ • Tag (value)                                                       │   │
│  │ • Interests (collection of tags)                                    │   │
│  │ • CompletedCourse                                                   │   │
│  │ • StudentID                                                         │   │
│  │                                                                      │   │
│  │ Package: domain.model.student                                       │   │
│  └──────────────────────────────────────────────────────────────────────┘   │
│                                                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐   │
│  │ Professor Aggregate:                                                 │   │
│  │ • Professor (Entity)                                                 │   │
│  │ • ProfessorView (Interface)                                          │   │
│  │ • AlleProfessoren (Collection)                                       │   │
│  │                                                                      │   │
│  │ Value Objects:                                                       │   │
│  │ • Email, WebLink, Topic, SubjectTag, InformationFile                │   │
│  │                                                                      │   │
│  │ Package: domain.model.professor                                     │   │
│  └──────────────────────────────────────────────────────────────────────┘   │
│                                                                              │
│  ┌──────────────────────────────────────────────────────────────────────┐   │
│  │ Administrator Aggregate:                                             │   │
│  │ • Administrator (Entity)                                             │   │
│  │ • AdministratorView (Interface)                                      │   │
│  │                                                                      │   │
│  │ Package: domain.model.administrator                                 │   │
│  └──────────────────────────────────────────────────────────────────────┘   │
│                                                                              │
│  Characteristics:                                                            │
│  • Pure Java - No framework dependencies                                     │
│  • No annotations (except validation)                                        │
│  • Business logic only                                                       │
│  • Immutable value objects                                                   │
└─────────────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────────────┐
│                        CROSS-CUTTING CONCERNS                                │
│         (Configuration, Security, Boot, Annotations, Shared)                 │
│                                                                              │
│  • config/           - Spring configuration (SecurityConfig, DataConfig)    │
│  • boot/             - Application bootstrap (main class, initializers)     │
│  • authentification/ - Security & authentication (transitional/legacy)      │
│  • error/            - Error handling controllers                            │
│  • shared/           - Logging aspects and shared infrastructure            │
│  • shared_resources/ - Custom annotation framework                          │
│  • general_annotations_production/ - Production annotations                 │
│                                                                              │
│  Note: These packages provide infrastructure but are not part of the        │
│        core onion layers. Config and boot can depend on all layers.         │
└─────────────────────────────────────────────────────────────────────────────┘
```

## Dependency Rule

**All dependencies point INWARD toward the domain:**

```
Adapter Layer  ──▶  Application Layer  ──▶  Domain Layer
    │                      │                      │
Framework Code        Use Cases            Business Logic
Spring MVC            Orchestration        Pure Java
Spring Data          Port Interfaces       Entities & VOs
```

## Package Structure

```
src/main/java/de/hhu/javax/gameofadvistors/
│
├── adapter/                          # ADAPTER LAYER
│   ├── in/                          # Input Adapters (Driving)
│   │   └── web/                     # Web Controllers
│   │       ├── LoginController.java
│   │       ├── LoginManagerController.java
│   │       ├── StudentController.java
│   │       ├── ProfessorController.java
│   │       ├── AdminController.java
│   │       ├── ErrorController.java
│   │       ├── UnknownController.java
│   │       └── dto/                 # Data Transfer Objects
│   │           └── StudentRegistrationDto.java
│   │
│   └── out/                         # Output Adapters (Driven)
│       └── persistence/             # Persistence Implementation
│           ├── StudentEntity.java          # JDBC Entity
│           ├── StudentJdbcRepository.java  # Spring Data Interface
│           ├── StudentMapper.java          # Domain ↔ Entity Mapper
│           ├── StudentRepositoryAdapter.java # Port Implementation
│           │
│           ├── ProfessorEntity.java        # JDBC Entity
│           ├── ProfessorJdbcRepository.java # Spring Data Interface
│           ├── ProfessorMapper.java        # Domain ↔ Entity Mapper
│           ├── ProfessorRepositoryAdapter.java # Port Implementation
│           │
│           └── AdministratorRepositoryAdapter.java # Port Implementation (config-based)
│
├── application/                     # APPLICATION LAYER
│   ├── service/                     # Application Services
│   │   ├── StudentApplicationService.java
│   │   ├── ProfessorApplicationService.java
│   │   ├── AdministratorApplicationService.java
│   │   └── UserRolesApplicationService.java
│   │
│   └── ports/                       # Port Interfaces
│       └── out/                     # Output Ports (for adapters to implement)
│           ├── StudentRepository.java
│           ├── ProfessorRepository.java
│           └── AdministratorRepository.java
│
├── domain/                          # DOMAIN LAYER
│   └── model/                       # Domain Model
│       ├── student/                 # Student Aggregate
│       │   ├── Student.java        # Entity
│       │   ├── Name.java           # Value Object (record)
│       │   ├── Tag.java            # Value Object (record)
│       │   ├── CompletedCourse.java # Value Object
│       │   ├── StudentID.java      # Value Object
│       │   └── Interests.java      # Value Object
│       │
│       ├── professor/               # Professor Aggregate
│       │   ├── Professor.java      # Entity
│       │   ├── ProfessorView.java  # View Interface
│       │   ├── AlleProfessoren.java # Professor Collection
│       │   ├── Email.java          # Value Object
│       │   ├── WebLink.java        # Value Object
│       │   ├── Topic.java          # Value Object
│       │   ├── SubjectTag.java     # Value Object
│       │   └── InformationFile.java # Value Object
│       │
│       └── administrator/           # Administrator Aggregate
│           ├── Administrator.java   # Entity
│           └── AdministratorView.java # View Interface
│
├── authentification/                # AUTHENTICATION & SECURITY (Legacy/Transitional)
│   ├── logger/
│   │   └── LoginHistoryLogger.java  # Login event tracking
│   ├── register/
│   │   └── PreaggregateStudent.java # Pre-aggregate pattern (transitional)
│   └── security/
│       ├── AppUserService.java      # User details service
│       └── ManagedAuthorities.java  # Authority management
│
├── boot/                            # APPLICATION BOOTSTRAP
│   ├── GameOfAdvistorsApplication.java # Spring Boot main class
│   ├── ServletInitializer.java     # WAR deployment support
│   ├── FlowGenerator.java          # Flow generation utility
│   └── annotations/
│       └── SpringBootApplicationDictionary.java # Boot annotations
│
├── config/                          # CONFIGURATION LAYER
│   ├── SecurityConfig.java         # Spring Security configuration
│   ├── SecurityConfigManager.java  # Security config management
│   ├── SecurityConfigManagerTestAccess.java # Test support
│   └── DataConfig.java             # Data source configuration
│
├── db_persistence/                  # DATABASE PERSISTENCE (Deprecated)
│   └── annotations/
│       └── DeprecatedConfiguration.java # Deprecated config marker
│
├── error/                           # ERROR HANDLING
│   └── Error_controller.java       # Global error controller
│
├── general_annotations_production/  # GENERAL ANNOTATIONS
│   ├── External.java               # External dependency marker
│   ├── ForIDE.java                 # IDE-specific annotation
│   ├── InactiveBean.java           # Inactive bean marker
│   ├── MayBeNull.java              # Nullability annotation
│   └── ProductiveExample.java      # Production example marker
│
├── shared/                          # SHARED INFRASTRUCTURE
│   └── mainintenance/
│       └── LoggingAspect.java      # AOP logging aspect
│
└── shared_resources/                # SHARED RESOURCES & ANNOTATIONS
    └── annotations/
        ├── LazyBean.java           # Lazy bean initialization
        ├── LazyResource.java       # Lazy resource loading
        ├── Legacy.java             # Legacy code marker
        ├── SemiDocumented.java     # Partial documentation marker
        └── ToBeClarified.java      # To be clarified marker
```

## Additional Package Layers

### Cross-Cutting Concerns & Supporting Infrastructure

Beyond the core Onion Architecture layers (Domain, Application, Adapter), the application includes additional packages that provide cross-cutting concerns and infrastructure support:

#### Authentication & Security (`authentification/`)
**Note**: This package is in a transitional state and contains legacy/mixed-layer code that predates the full Onion Architecture implementation.

- **`logger/`**: Login history tracking and audit logging
  - `LoginHistoryLogger.java` - Tracks user login events for security auditing
  
- **`register/`**: Registration pre-processing (transitional)
  - `PreaggregateStudent.java` - Legacy pre-aggregate pattern (being phased out in favor of DTOs)
  
- **`security/`**: Spring Security integration
  - `AppUserService.java` - Implements `UserDetailsService` for Spring Security
  - `ManagedAuthorities.java` - Manages user roles and authorities

#### Application Bootstrap (`boot/`)
Application startup and initialization components.

- `GameOfAdvistorsApplication.java` - Spring Boot main application class with `@SpringBootApplication`
- `ServletInitializer.java` - Support for WAR deployment to external servlet containers
- `FlowGenerator.java` - Application flow generation and initialization utility
- `annotations/SpringBootApplicationDictionary.java` - Documentation for boot-related annotations

#### Configuration Layer (`config/`)
Spring framework configuration and bean wiring.

- `SecurityConfig.java` - Spring Security configuration (authentication, authorization, CSRF)
- `SecurityConfigManager.java` - Security configuration management utilities
- `SecurityConfigManagerTestAccess.java` - Test-specific security configuration access
- `DataConfig.java` - Database and data source configuration

#### Error Handling (`error/`)
Global error handling and custom error pages.

- `Error_controller.java` - Spring MVC global error controller for custom error pages

#### Legacy & Deprecated (`db_persistence/`)
Contains deprecated configuration components kept for backward compatibility.

- `annotations/DeprecatedConfiguration.java` - Marker annotation for deprecated configuration classes

#### Shared Infrastructure (`shared/`)
Application-wide infrastructure components.

- `mainintenance/LoggingAspect.java` - AOP-based logging aspect for cross-cutting logging concerns

#### Annotation Frameworks
Two packages provide custom annotations for code documentation and metadata:

**`general_annotations_production/`** - Production-oriented annotations:
- `External.java` - Marks external dependencies or third-party integrations
- `ForIDE.java` - IDE-specific annotations for tooling support
- `InactiveBean.java` - Marks Spring beans that are conditionally inactive
- `MayBeNull.java` - Nullability documentation (supplementing `@Nullable`)
- `ProductiveExample.java` - Marks classes as production-ready examples

**`shared_resources/annotations/`** - Resource and lifecycle annotations:
- `LazyBean.java` - Marks beans for lazy initialization
- `LazyResource.java` - Marks resources for lazy loading
- `Legacy.java` - Identifies legacy code requiring refactoring
- `SemiDocumented.java` - Marks partially documented code
- `ToBeClarified.java` - Flags code requiring clarification or review

### Package Layer Guidelines

**Dependency Rules:**
- `config/` can depend on ALL layers (it wires the application together)
- `boot/` can depend on configuration and all application layers
- `authentification/` should gradually migrate toward proper adapter layer patterns
- `shared/` and annotation packages should have no dependencies on business logic
- `error/` is part of the adapter layer (web concern)

## Data Flow Example: Student Registration

```
1. HTTP Request
   └─▶ LoginController (adapter.in.web)
       │ @PostMapping("/post_first_login_student")
       │ Receives: StudentRegistrationDto (form binding)
       │
       └─▶ StudentApplicationService (application.service)
           │ createStudentFromRegistration(...)
           │ Creates: Student domain object
           │
           ├─▶ Domain Model (domain.model.student)
           │   │ new Student(id, name, courses, tags)
           │   │ new Name(firstName, lastName)
           │   │ new Tag(interest)
           │   │
           │   └─▶ Pure domain objects created
           │
           └─▶ StudentRepository Port (application.ports.out)
               │ save(Student): Student
               │
               └─▶ StudentRepositoryAdapter (adapter.out.persistence)
                   │ Implements port interface
                   │
                   ├─▶ StudentMapper
                   │   │ toDomain(entity)
                   │   │ toEntity(domain)
                   │   │
                   │   └─▶ StudentEntity (persistence model)
                   │
                   └─▶ StudentJdbcRepository (Spring Data)
                       │ save(entity)
                       │
                       └─▶ Database (PostgreSQL)
```

## Key Benefits

### 1. Separation of Concerns
- **Domain Layer**: Contains only business logic, no technical concerns
- **Application Layer**: Orchestrates use cases, defines ports
- **Adapter Layer**: Handles all framework/infrastructure concerns

### 2. Dependency Inversion
- High-level modules (domain) don't depend on low-level modules (infrastructure)
- Both depend on abstractions (port interfaces)

### 3. Testability
- **Domain**: Unit tests with no mocks (pure business logic)
- **Application**: Unit tests with mocked ports
- **Adapters**: Integration tests with real frameworks

### 4. Framework Independence
- Domain model is pure Java
- Can swap Spring for another framework without touching domain
- Can swap PostgreSQL for MongoDB by creating new adapter

### 5. Flexibility
- Easy to add new input adapters (REST API, GraphQL, CLI)
- Easy to add new output adapters (different databases, message queues)
- Changes in one adapter don't affect others

## Comparison: Before vs After

### Before (With Preaggregates ❌)
```java
// Anti-pattern: PreaggregateStudent in wrong layer
@Controller
public class LoginController {
    @PostMapping("/post_first_login_student")
    public String postFirstLoginStudent(@NotNull PreaggregateStudent student) {
        // Mixing concerns - form binding and domain logic
        service.createStudentWithPreaggregateData(student);
    }
}
```

**Problems:**
- PreaggregateStudent violated layer boundaries
- Mixed form binding with domain concepts
- Created coupling between controller and domain
- Hard to test independently

### After (Onion Architecture ✅)
```java
// Proper separation of concerns
@Controller
public class LoginController {
    private final StudentApplicationService studentApplicationService;
    
    @PostMapping("/post_first_login_student")
    public String postFirstLoginStudent(@NotNull StudentRegistrationDto dto) {
        // DTO stays in adapter layer
        studentApplicationService.createStudentFromRegistration(
            dto.getFirstname(), dto.getLastname(), 
            dto.getUnikennung(), dto.getInteressen());
    }
}
```

**Benefits:**
- DTO belongs in adapter layer
- Application service creates domain objects
- Clean separation between layers
- Easy to test each layer independently

## Port Interface Pattern

```java
// Application layer defines the interface (Port)
package application.ports.out;

public interface StudentRepository {
    Student save(Student student);
    Optional<Student> findById(Long id);
}

// Adapter layer implements the interface
package adapter.out.persistence;

@Repository
public class StudentRepositoryAdapter implements StudentRepository {
    private final StudentJdbcRepository jdbcRepository;
    
    public Student save(Student student) {
        StudentEntity entity = StudentMapper.toEntity(student);
        StudentEntity saved = jdbcRepository.save(entity);
        return StudentMapper.toDomain(saved);
    }
}
```

## Legacy Code

The `legacy/` directory contains the old implementation for reference and backward compatibility. It is kept separate and not actively maintained. New development follows the Onion Architecture pattern described in this document.

## Complete Implementation Status

### Application Layer - Services (✅ Complete)
- **StudentApplicationService** - Manages student lifecycle and operations
- **ProfessorApplicationService** - Manages professor operations  
- **AdministratorApplicationService** - Manages administrator access
- **UserRolesApplicationService** - Manages user role assignment

### Application Layer - Ports (✅ Complete)
- **StudentRepository** - Port for student persistence
- **ProfessorRepository** - Port for professor persistence
- **AdministratorRepository** - Port for administrator data access

### Adapter Layer - Persistence (✅ Complete)
- **StudentRepositoryAdapter** - Implements StudentRepository using Spring Data JDBC
  - StudentEntity
  - StudentJdbcRepository
  - StudentMapper
- **ProfessorRepositoryAdapter** - Implements ProfessorRepository using Spring Data JDBC
  - ProfessorEntity
  - ProfessorJdbcRepository
  - ProfessorMapper  
- **AdministratorRepositoryAdapter** - Implements AdministratorRepository using configuration properties
  - Loads administrators from `application.properties`

### Domain Layer (✅ Complete)
- **Student Aggregate** - Student entity with Name, CompletedCourse, Tag value objects
- **Professor Aggregate** - Professor entity with Email, WebLink, Topic, SubjectTag
- **Administrator Aggregate** - Administrator entity with AdministratorView interface

## Further Reading

- **Hexagonal Architecture** by Alistair Cockburn
- **Clean Architecture** by Robert C. Martin
- **Domain-Driven Design** by Eric Evans
- **Implementing Domain-Driven Design** by Vaughn Vernon
