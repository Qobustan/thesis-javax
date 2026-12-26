# Remaining Tasks - Game of Advisors Project

This document lists all remaining tasks based on the project specification ("Game of Advisors - Thesis is coming!").

## ✅ Completed: Aggregate & Database Optimization

### What Was Done
- **Database Schema**: Fixed all critical issues (missing PKs, wrong data types, added constraints & indexes)
- **Aggregate-DB Mapping**: Removed fragile reflection, made type-safe with proper factory methods
- **Transaction Management**: Added @Transactional annotations to prevent lost updates
- **ArchUnit Compliance**: All architecture tests passing
- **Security**: CodeQL scan shows 0 vulnerabilities

---

## 📋 Functionality Requirements (Still To Verify/Complete)

### 1. Person Profiles (Betreuende)
- [ ] **Profile Creation**: Admin can create professor profiles
- [ ] **Profile Information**: Name, email, Fachgebiete (subject tags)
- [ ] **File Upload System**:
  - [ ] Support for PDF, ZIP, and Markdown files (max 10MB)
  - [ ] Metadata: uploader, upload date, title, optional description
  - [ ] Markdown files rendered as HTML (with `<script>` tag prevention)
  - [ ] PDF/ZIP files as downloadable links
- [ ] **Links**: Professors can add web links (URL + display text)
- [ ] **Topics (Themen)**:
  - [ ] Title (required), Markdown description (optional, rendered as HTML)
  - [ ] Required courses (Veranstaltungen) for eligibility
  - [ ] Files and links per topic
  - [ ] Subject tags per topic

### 2. Browsing and Filtering
- [ ] **Browse All Profiles**: Students can view all professor profiles
- [ ] **Browse All Topics**: Overview of all thesis topics
- [ ] **Filter by Interests**: Filter professors and topics by subject tags

### 3. Matching System
- [ ] **Student Registration**: Students enter completed courses and interests
- [ ] **Match Algorithm**: Find topics where:
  - Student meets course requirements
  - Topic tags match student interests
- [ ] **Sorted Results**: Display matches sorted by relevance

### 4. Administrator Functions
- [ ] **Load Admins from Config**: Read admin GitHub users from configuration file
- [ ] **Grant Professor Role**: Admins can assign professor role to users
- [ ] **No Code Recompilation**: Adding new admin requires only config change + restart

---

## 🎨 Accessibility (To Test)

According to specification, the application must be accessible:
- [ ] **Screen Reader Compatible**: All elements properly labeled
- [ ] **Keyboard Navigation**: Full app usable without mouse
- [ ] **Color Blind Friendly**: Don't rely solely on color for information
- [ ] **Alt Attributes**: All images have alt text (empty if decorative)
- [ ] **Semantic HTML**: Correct use of `<table>`, `<ol>`, `<ul>`, headers
- [ ] **Test with Tools**: Verify with accessibility checkers

---

## 🏗️ Architecture (Mostly Complete, Verify)

- [x] **Onion Architecture**: Structure verified by ArchUnit
- [x] **ArchUnit Rules**: Custom rules implemented and passing
- [ ] **Gradle Submodules**: Consider if additional module separation needed
- [ ] **Domain Services**: Verify proper placement between domain model and application layer

---

## 🔐 Authentication & Authorization (To Verify)

- [ ] **GitHub OAuth**: Configured and working
- [ ] **Three Roles**: Student, Professor (Betreuende), Admin
- [ ] **Admin via Config**: Loaded from properties file (no DB)
- [ ] **Professor Role Assignment**: Admins can grant, no restart required
- [ ] **Access Control**: Verify no unauthorized access to protected resources
- [ ] **XSS Prevention**: Ensure JavaScript cannot be injected
- [ ] **No Secrets in Git**: Verify git history is clean

---

## 🚀 Deployment & Operations

- [ ] **Docker Compose**: Verify `docker compose up` starts the app
- [ ] **Gradle Build**: Verify `./gradlew bootJar` builds without errors
- [ ] **Database Integration**: Test with PostgreSQL in Docker
- [ ] **Environment Variables**: Properly configured for deployment
- [ ] **Flyway Migrations**: Test V1 and V2 migrations on fresh DB

---

## 💻 Code Quality

- [x] **Code Formatting**: Spotless configured
- [ ] **Spotless Applied**: Run `./gradlew spotlessApply` to format all code
- [ ] **SpotBugs**: Run `./gradlew spotbugsMain` and review findings
- [ ] **Naming Conventions**: Verify Java conventions followed
- [ ] **No Primitive Obsession**: Check for proper use of value objects (✅ mostly done)

---

## 📚 Documentation (arc42)

- [ ] **Context Boundary**: Create context diagram showing external systems
- [ ] **Level-1 Building Blocks**: Document main components
- [ ] **Component Descriptions**: Explain each building block
- [ ] **Database Schema**: Document the new V2 schema changes
- [ ] **Deployment View**: How to deploy with Docker
- [ ] **Quality Requirements**: Document performance, security goals
- [ ] **Spell Check**: Run spell checker on all docs

---

## 🧪 Testing

### Current Status
- 157/159 tests passing
- 2 pre-existing failures in FlowGeneratorTest (unrelated to this work)

### To Add/Verify
- [ ] **Integration Tests**: Test full user scenarios (registration, matching, browsing)
- [ ] **Repository Tests**: Verify aggregate persistence works with real DB
- [ ] **Mapper Tests**: Ensure Student/Professor can be saved and loaded correctly
- [ ] **Edge Cases**: Test with empty collections, null values, boundary conditions
- [ ] **Concurrency Tests**: Verify no race conditions with concurrent saves
- [ ] **PITest**: Run mutation testing to verify test quality
- [ ] **Test Naming**: Ensure all tests have clear @DisplayName or descriptive names
- [ ] **Test Structure**: Follow AAA pattern (Arrange-Act-Assert)
- [ ] **Test Coverage**: Aim for 80-90% (avoid useless tests for generated code)

---

## ✅ Git Best Practices (Ongoing)

- [x] **Meaningful Commits**: Each commit represents one logical change
- [x] **Commit Messages**: Descriptive and helpful
- [ ] **No Database Data**: Verify no DB dumps in history
- [ ] **No Build Artifacts**: Ensure .gitignore excludes build outputs
- [ ] **No Secrets**: Double-check no passwords/tokens in history

---

## 🔧 Correctness & Concurrency

- [x] **Transaction Management**: Added @Transactional to repositories
- [ ] **Optimistic Locking**: Consider adding @Version to aggregates for concurrent updates
- [ ] **Lost Update Prevention**: Test what happens when two admins edit same professor
- [ ] **Aggregate Consistency**: Verify all modifications go through aggregate root
- [ ] **Immutable Collections**: Ensure getters return unmodifiable collections (✅ done for most)

---

## 📊 Performance & Scalability

The new indexes should help, but verify:
- [ ] **Query Performance**: Test filtering/searching with large datasets
- [ ] **N+1 Problems**: Check for unnecessary DB queries
- [ ] **Batch Operations**: Consider if batch inserts/updates needed
- [ ] **Connection Pooling**: Configure HikariCP properly

---

## 🎯 Example Scenario (From Spec)

Test this complete workflow:
1. [ ] Admin logs in via GitHub OAuth
2. [ ] Admin creates professor "Karla Turing"
3. [ ] Karla uploads a Markdown supervision guide
4. [ ] Karla adds tags: "Compilerbau", "Formale Methoden"
5. [ ] Student "Peter von Neumann" searches for "Compilerbau"
6. [ ] Peter finds Karla (even though she has no specific topics yet)
7. [ ] Peter views Karla's profile and reads the supervision guide (rendered as HTML)

---

## 🐛 Known Issues to Fix

1. **FlowGeneratorTest Failures**: 2 tests failing in FlowGeneratorTest (unrelated to DB changes)
2. **Topic Reconstruction**: Verify Topic entity with nested collections persists correctly
3. **File Upload Paths**: Ensure file system storage works correctly (max 10MB, no conflicts)

---

## 📝 Summary: Priority Order

### High Priority (Blocks Core Functionality)
1. Test database migrations with actual PostgreSQL
2. Verify file upload and Markdown rendering works
3. Test the matching algorithm with sample data
4. Fix FlowGeneratorTest failures

### Medium Priority (Important for Quality)
1. Run SpotBugs and address findings
2. Add integration tests for key scenarios
3. Complete arc42 documentation
4. Test with screen reader for accessibility

### Low Priority (Nice to Have)
1. Performance testing under load
2. PITest mutation testing
3. Additional edge case tests
4. Consider optimistic locking for high-concurrency scenarios

---

## 🎓 Project Assessment Checklist

Based on the specification's evaluation criteria:

### Geschäftslogik (Business Logic)
- [x] Aggregate size reasonable (Student, Professor, Administrator)
- [x] Value objects used where appropriate (Email, Name, Tag, etc.)
- [x] No primitive obsession (using proper domain types)
- [x] DTOs for data transfer (PersistenceInformationFile, etc.)
- [ ] Verify controller methods don't have too many parameters

### Accessibility
- [ ] Test with screen reader
- [ ] Keyboard-only navigation
- [ ] Color contrast sufficient
- [ ] Semantic HTML used

### Architektur
- [x] Onion Architecture enforced by ArchUnit
- [x] Domain layer has no dependencies on adapters
- [x] ArchUnit rules automated

### Authentifizierung
- [ ] Three roles working correctly
- [ ] GitHub OAuth functional
- [ ] No unauthorized access possible
- [ ] XSS prevention verified

### Betrieb (Operations)
- [ ] Docker Compose works
- [ ] `./gradlew bootJar` successful
- [ ] Can be deployed to server

### Code
- [ ] Spotless formatting applied
- [ ] SpotBugs findings reviewed
- [ ] Java conventions followed

### Dokumentation
- [ ] arc42 template used
- [ ] Context boundary with diagram
- [ ] Building block view
- [ ] Spell-checked

### Funktionalität
- [ ] All features from specification work
- [ ] Example scenario executes successfully

### Git
- [x] Commits are atomic and meaningful
- [ ] No database data in history

### Korrektheit
- [ ] No race conditions
- [ ] No lost updates
- [ ] Aggregates properly encapsulated

### Testing
- [ ] 80-90% coverage
- [ ] Tests well-structured (AAA)
- [ ] Tests have meaningful assertions
- [ ] Test names/DisplayNames are clear

---

**Generated**: 2026-02-17
**Status**: Aggregate & Database optimization completed. Core functionality and testing remain.
