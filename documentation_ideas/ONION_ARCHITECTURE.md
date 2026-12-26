# Onion Architecture - Migration Guide

## Overview

This project is being refactored to follow the **Onion Architecture** pattern to improve maintainability and separation of concerns.

## Architecture Layers

### 🧅 Core: Domain Layer (`domain/`)
**Purpose**: Contains pure business logic with NO framework dependencies.

**Location**: `de.hhu.javax.gameofadvistors.domain`

**Contents**:
- `model/`: Domain entities and value objects (POJOs)
  - `student/`: Student aggregate (Student, Name, CompletedCourse, Tag, etc.)
  - `professor/`: Professor aggregate
  - `administrator/`: Administrator aggregate

**Rules**:
- ✅ Pure Java objects (POJOs)
- ✅ Business logic and invariants
- ❌ NO Spring annotations (@Component, @Service, @Repository, @Entity, @Id, etc.)
- ❌ NO dependencies on outer layers
- ❌ NO infrastructure concerns

### 🔵 Application Layer (`application/`)
**Purpose**: Orchestrates use cases and defines interfaces for communication.

**Location**: `de.hhu.javax.gameofadvistors.application`

**Contents**:
- `ports/`: Interfaces (contracts between layers)
  - `in/`: Input ports (future - use case interfaces)
  - `out/`: Output ports (repository interfaces, external service interfaces)
- `service/`: Application services (use case implementations)

**Rules**:
- ✅ Can depend on domain layer
- ✅ Defines @Service classes for orchestration
- ✅ Defines interfaces (ports) for infrastructure
- ❌ NO direct dependencies on adapter layer (use interfaces instead)
- ❌ NO database-specific code
- ❌ NO REST-specific code

### 🟢 Adapter Layer (`adapter/`)
**Purpose**: Framework-specific implementations and infrastructure.

**Location**: `de.hhu.javax.gameofadvistors.adapter`

**Contents**:
- `in/`: Incoming adapters
  - `web/`: REST controllers, Spring MVC controllers
- `out/`: Outgoing adapters
  - `persistence/`: Repository implementations, Spring Data JDBC entities, database code

**Rules**:
- ✅ Can depend on application and domain layers
- ✅ Implements the ports (interfaces) defined by application layer
- ✅ Contains all framework-specific code (@Controller, @Repository, Spring Data annotations)
- ✅ Converts between framework data structures and domain models

### ⚙️ Configuration Layer (`config/`)
**Purpose**: Wiring all layers together.

**Location**: `de.hhu.javax.gameofadvistors.config`

**Contents**:
- Spring @Configuration classes
- Security configuration
- Database configuration  
- Bean definitions

**Rules**:
- ✅ Can depend on ALL layers (it wires everything together)

### 📦 Shared Layer (`shared/`)
**Purpose**: Cross-cutting concerns and utilities.

**Location**: `de.hhu.javax.gameofadvistors.shared`

**Contents**:
- Custom annotations
- Utility classes
- Common constants

**Rules**:
- ✅ Can be accessed by any layer

## Migration Status

### ✅ Completed
- Domain model classes created in `domain/model/` (Student, Professor, Administrator)
- Domain models are pure POJOs without Spring annotations
- Package documentation added (package-info.java files)
- Old classes marked with `@Deprecated` pointing to new locations

### 🚧 In Progress / Future Work
- Application services in `application/service/`
- Repository interfaces in `application/ports/out/`
- Controller implementations in `adapter/in/web/`
- Repository implementations in `adapter/out/persistence/`
- Moving configuration classes to `config/`
- Moving shared resources to `shared/`
- Updating all imports to use new structure

### 📋 Old Structure (Deprecated)
The old package structure is still functional but marked as deprecated:
- `user_roles/domain_aggregates/` → Use `domain/model/` instead
- `authentification/` → Use `adapter/in/web/` for controllers
- `profiles_registration_templates_manager/` → Use `adapter/in/web/` for controllers
- `db_persistence/` → Use `config/` for configuration

## Dependency Rules

```
     ┌──────────────────────┐
     │   Adapter (Green)    │  ← Framework-specific (Spring, Spring Data JDBC, REST)
     │  in/web, out/persist │
     └──────────┬───────────┘
                │
     ┌──────────▼───────────┐
     │ Application (Blue)   │  ← Use cases, ports/interfaces
     │  ports, service      │
     └──────────┬───────────┘
                │
     ┌──────────▼───────────┐
     │   Domain (Core)      │  ← Pure business logic (no Spring!)
     │      model/          │
     └──────────────────────┘

            ▲
            │
     [Config wires all layers]
```

**Key Rule**: Dependencies always point INWARD (toward the core).

## Example: Student Aggregate

### Old Structure (Deprecated)
```
user_roles/domain_aggregates/student/Student.java  (@Deprecated - has Spring Data JDBC annotations)
user_roles/domain_aggregates/student/StudentRepository.java  (@Deprecated)
user_roles/domain_aggregates/student/StudentService.java  (@Deprecated)
```

### New Structure
```
domain/model/student/Student.java  (Pure POJO, no Spring annotations)
domain/model/student/Name.java  (Value object)
domain/model/student/CompletedCourse.java  (Value object)
domain/model/student/Tag.java  (Value object)

application/ports/out/StudentRepository.java  (Interface - future)
application/service/StudentApplicationService.java  (Use case logic - implemented)

adapter/out/persistence/StudentEntity.java  (Spring Data JDBC entity with annotations - future)
adapter/out/persistence/StudentRepositoryImpl.java  (Repository implementation - future)
adapter/in/web/StudentController.java  (REST controller - implemented)
```

## Next Steps

1. Create application services that use the new domain models
2. Create adapter implementations (controllers, repositories)
3. Update imports throughout codebase to use new structure
4. Gradually migrate code from old structure to new
5. Eventually remove @Deprecated classes (in future PRs)

## Benefits

- ✅ **Testability**: Domain logic can be tested without Spring/database
- ✅ **Maintainability**: Clear separation of concerns
- ✅ **Flexibility**: Easy to swap infrastructure (e.g., change database)
- ✅ **Dependencies**: Core business logic has no framework dependencies

## References

- Onion Architecture: https://jeffreypalermo.com/2008/07/the-onion-architecture-part-1/
- Hexagonal Architecture: https://alistair.cockburn.us/hexagonal-architecture/
- Clean Architecture: https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html
