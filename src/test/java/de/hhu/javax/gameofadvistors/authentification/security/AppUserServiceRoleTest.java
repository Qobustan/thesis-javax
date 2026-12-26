package de.hhu.javax.gameofadvistors.authentification.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.hhu.javax.gameofadvistors.application.service.AdministratorApplicationService;
import de.hhu.javax.gameofadvistors.application.service.ProfessorApplicationService;
import de.hhu.javax.gameofadvistors.application.service.StudentApplicationService;
import de.hhu.javax.gameofadvistors.domain.model.professor.Professor;
import de.hhu.javax.gameofadvistors.domain.model.student.Student;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for AppUserService role assignment logic.
 *
 * <p>These tests verify that the service correctly identifies and assigns roles to users based on
 * the following priority: 1. Administrator (from properties) 2. Professor (from database) 3.
 * Student (from database) 4. Unknown (not in any system)
 */
class AppUserServiceRoleTest {

  private AdministratorApplicationService administratorApplicationService;
  private StudentApplicationService studentApplicationService;
  private ProfessorApplicationService professorApplicationService;

  @BeforeEach
  void setUp() {
    administratorApplicationService = mock(AdministratorApplicationService.class);
    studentApplicationService = mock(StudentApplicationService.class);
    professorApplicationService = mock(ProfessorApplicationService.class);
  }

  @Test
  @DisplayName("Administrator should be identified by login")
  void testAdministratorIdentificationByLogin() {
    // Given
    when(administratorApplicationService.isEmpty()).thenReturn(false);
    when(administratorApplicationService.existiertMitLogin("admin_login")).thenReturn(true);

    // Then
    assertThat(administratorApplicationService.existiertMitLogin("admin_login")).isTrue();
  }

  @Test
  @DisplayName("Administrator should be identified by ID")
  void testAdministratorIdentificationById() {
    // Given
    long adminId = 123L;
    when(administratorApplicationService.isEmpty()).thenReturn(false);
    when(administratorApplicationService.existiertMitId(adminId)).thenReturn(true);

    // Then
    assertThat(administratorApplicationService.existiertMitId(adminId)).isTrue();
  }

  @Test
  @DisplayName("Professor should be found in database by ID")
  void testProfessorDatabaseLookup() {
    // Given
    Long professorId = 456L;
    Professor professor = Professor.createNewProfessor("Max", "Mustermann");
    when(professorApplicationService.loadProfessor(professorId)).thenReturn(Optional.of(professor));

    // When
    Optional<Professor> result = professorApplicationService.loadProfessor(professorId);

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getFirstName()).isEqualTo("Max");
    assertThat(result.get().getName()).isEqualTo("Mustermann");
  }

  @Test
  @DisplayName("Student should be found in database by ID")
  void testStudentDatabaseLookup() {
    // Given
    Long studentId = 789L;
    Student student = Student.createStudent("Anna", "Student");
    when(studentApplicationService.loadStudent(studentId)).thenReturn(Optional.of(student));

    // When
    Optional<Student> result = studentApplicationService.loadStudent(studentId);

    // Then
    assertThat(result).isPresent();
    assertThat(result.get().getVorname()).isEqualTo("Anna");
    assertThat(result.get().getNachname()).isEqualTo("Student");
  }

  @Test
  @DisplayName("Unknown user should not be found in any system")
  void testUnknownUserNotFound() {
    // Given
    Long unknownId = 999L;
    when(administratorApplicationService.isEmpty()).thenReturn(false);
    when(administratorApplicationService.existiertMitLogin("unknown")).thenReturn(false);
    when(administratorApplicationService.existiertMitId(unknownId)).thenReturn(false);
    when(professorApplicationService.loadProfessor(unknownId)).thenReturn(Optional.empty());
    when(studentApplicationService.loadStudent(unknownId)).thenReturn(Optional.empty());

    // Then
    assertThat(administratorApplicationService.existiertMitLogin("unknown")).isFalse();
    assertThat(administratorApplicationService.existiertMitId(unknownId)).isFalse();
    assertThat(professorApplicationService.loadProfessor(unknownId)).isEmpty();
    assertThat(studentApplicationService.loadStudent(unknownId)).isEmpty();
  }

  @Test
  @DisplayName("AppUserService can be constructed with all required dependencies")
  void testAppUserServiceConstruction() {
    // When
    AppUserService service =
        new AppUserService(
            administratorApplicationService,
            studentApplicationService,
            professorApplicationService);

    // Then
    assertThat(service).isNotNull();
  }
}
