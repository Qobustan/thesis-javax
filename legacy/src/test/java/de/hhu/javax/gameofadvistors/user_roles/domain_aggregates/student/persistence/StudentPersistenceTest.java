package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.hhu.javax.gameofadvistors.authentification.register.PreaggregateStudent;
import de.hhu.javax.gameofadvistors.boot.GameOfAdvistorsApplication;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.Student;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.StudentRepository;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.StudentService;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources.Name;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest(classes = GameOfAdvistorsApplication.class)
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@Import(StudentService.class)
public class StudentPersistenceTest {

  /*
   * Unterdrücke die falsche IDE-Warnung, dass autowired fehlschlage...
   */
  @SuppressWarnings("all")
  @Autowired
  private StudentRepository studentRepository;

  @Autowired @LazyResource private StudentService studentService;

  @Test
  @DisplayName("Ein Student kann mit einem Namen angelegt und in der Datenbank gespeichert werden")
  public void createStudentWithPreaggregateData_ShouldReturnStudent() {
    StudentService persistence_student = new StudentService(this.studentRepository);
    Name name = new Name("Müsemma", "Nesr");
    Student createdStudent = persistence_student.createStudent(name);
    assertThat(createdStudent).isNotNull();
    assertThat(createdStudent.getName()).isEqualTo(name);
    assertThat(createdStudent.getId()).isNotNull();
  }

  @Test
  @DisplayName("Ein Student kann über ein Preaggregat geladen werden")
  public void findStudentWithPreaggregateData_ShouldReturnStudent() {
    StudentService persistence_student = new StudentService(this.studentRepository);

    PreaggregateStudent preaggregateStudent = mock(PreaggregateStudent.class);
    PreaggregateStudent preaggregateStudent1 = new PreaggregateStudent();
    when(preaggregateStudent.packPreaggregateStudent()).thenReturn(preaggregateStudent1);
    when(preaggregateStudent.getFirstname()).thenReturn("Müsemma");
    when(preaggregateStudent.getLastname()).thenReturn("Nesr");
    when(preaggregateStudent.getUnikennung()).thenReturn("abc1234");

    Student createdStudent =
        persistence_student.createStudentWithPreaggregateData(preaggregateStudent);

    assertThat(createdStudent).isNotNull();
    assertThat(createdStudent.getId()).isNotNull();
  }
}
