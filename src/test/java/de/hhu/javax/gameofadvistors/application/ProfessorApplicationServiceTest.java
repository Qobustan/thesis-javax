package de.hhu.javax.gameofadvistors.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.hhu.javax.gameofadvistors.application.ports.out.ProfessorRepository;
import de.hhu.javax.gameofadvistors.application.service.ProfessorApplicationService;
import de.hhu.javax.gameofadvistors.application.service.StudentApplicationService;
import de.hhu.javax.gameofadvistors.domain.model.professor.Professor;
import de.hhu.javax.gameofadvistors.domain.model.student.Student;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Unit tests for ProfessorApplicationService, in particular the assignProfessorRole use case. */
class ProfessorApplicationServiceTest {

  private ProfessorRepository professorRepository;
  private StudentApplicationService studentApplicationService;
  private ProfessorApplicationService service;

  @BeforeEach
  void setUp() {
    professorRepository = mock(ProfessorRepository.class);
    studentApplicationService = mock(StudentApplicationService.class);
    service = new ProfessorApplicationService(professorRepository, studentApplicationService);
  }

  @Test
  @DisplayName("assignProfessorRole creates professor from existing student and inserts into DB")
  void testAssignProfessorRoleCreatesAndInsertsProfessor() {
    Long githubId = 42L;
    Student student = Student.createStudent("Max", "Mustermann");
    Professor savedProfessor =
        Professor.reconstructFromPersistence(
            githubId, "Max", "Mustermann", null, Set.of(), Set.of(), Set.of(), Set.of());

    when(studentApplicationService.loadStudent(githubId)).thenReturn(Optional.of(student));
    when(professorRepository.existsById(githubId)).thenReturn(false);
    when(professorRepository.insert(any(Professor.class))).thenReturn(savedProfessor);

    Professor result = service.assignProfessorRole(githubId);

    assertThat(result).isNotNull();
    assertThat(result.getId()).isEqualTo(githubId);
    assertThat(result.getFirstName()).isEqualTo("Max");
    assertThat(result.getName()).isEqualTo("Mustermann");
    verify(professorRepository).insert(any(Professor.class));
  }

  @Test
  @DisplayName("assignProfessorRole throws IllegalArgumentException when student is not found")
  void testAssignProfessorRoleThrowsWhenStudentNotFound() {
    Long unknownId = 99L;
    when(studentApplicationService.loadStudent(unknownId)).thenReturn(Optional.empty());
    when(professorRepository.existsById(unknownId)).thenReturn(false);

    assertThatThrownBy(() -> service.assignProfessorRole(unknownId))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(unknownId.toString());
  }

  @Test
  @DisplayName(
      "assignProfessorRole throws IllegalArgumentException when person already has professor role")
  void testAssignProfessorRoleThrowsWhenAlreadyProfessor() {
    Long existingId = 77L;
    when(professorRepository.existsById(existingId)).thenReturn(true);

    assertThatThrownBy(() -> service.assignProfessorRole(existingId))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(existingId.toString());
  }

  @Test
  @DisplayName("removeProfessorRole deletes professor from repository")
  void testRemoveProfessorRoleDeletesProfessor() {
    Long githubId = 42L;
    when(professorRepository.existsById(githubId)).thenReturn(true);

    service.removeProfessorRole(githubId);

    verify(professorRepository).deleteById(githubId);
  }

  @Test
  @DisplayName(
      "removeProfessorRole throws IllegalArgumentException when person does not have professor role")
  void testRemoveProfessorRoleThrowsWhenNotProfessor() {
    Long unknownId = 99L;
    when(professorRepository.existsById(unknownId)).thenReturn(false);

    assertThatThrownBy(() -> service.removeProfessorRole(unknownId))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining(unknownId.toString());
  }
}
