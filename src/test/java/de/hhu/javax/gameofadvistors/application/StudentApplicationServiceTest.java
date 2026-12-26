package de.hhu.javax.gameofadvistors.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.hhu.javax.gameofadvistors.application.ports.out.StudentRepository;
import de.hhu.javax.gameofadvistors.application.service.StudentApplicationService;
import de.hhu.javax.gameofadvistors.domain.model.student.Student;
import java.util.ArrayList;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Unit tests for StudentApplicationService, in particular the createStudentFromRegistration use case. */
class StudentApplicationServiceTest {

  private StudentRepository studentRepository;
  private StudentApplicationService service;

  @BeforeEach
  void setUp() {
    studentRepository = mock(StudentRepository.class);
    service = new StudentApplicationService(studentRepository);
  }

  @Test
  @DisplayName("createStudentFromRegistration uses insert() to avoid UPDATE failure for new students with GitHub ID")
  void testCreateStudentFromRegistrationUsesInsert() {
    Long githubId = 115397165L;
    Student savedStudent =
        Student.createFromRegistrationWithId(githubId, "Max", "Mustermann", java.util.Set.of());

    when(studentRepository.insert(any(Student.class))).thenReturn(savedStudent);

    Student result =
        service.createStudentFromRegistration(
            githubId, "Max", "Mustermann", "mmusterm", new ArrayList<>());

    assertThat(result).isNotNull();
    assertThat(result.getId()).isEqualTo(githubId);
    verify(studentRepository).insert(any(Student.class));
  }
}
