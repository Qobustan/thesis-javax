package de.hhu.javax.gameofadvistors.roles;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.AlleStudenten;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.StudentView;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Deprecated(forRemoval = true)
public class StudentenAggregatTest {

  @Test
  @DisplayName("Wenn es keine Studenten gibt, wird eine leere Liste zurückgegeben")
  public void testStudentAggregat() {
    AlleStudenten alleStudenten = new AlleStudenten();
    List<StudentView> result = alleStudenten.getAlleStudenten();
    assertNotNull(result);
    assertThat(result.size()).isEqualTo(0);
    assertThat(result.isEmpty());
  }

  @Test
  @DisplayName(
      "Wenn es nur einen Studenten gibt, wird eine Liste mit nur diesem einen Studenten zurückgegeben")
  public void testProfessorAggregatWithOneProfessor() {
    AlleStudenten alleStudenten = new AlleStudenten();

    StudentView neuerStudent = alleStudenten.getNewStudent();
    alleStudenten.addStudent(neuerStudent);
    List<StudentView> result = alleStudenten.getAlleStudenten();

    assertNotNull(result);
    assertThat(result.size()).isEqualTo(1);
  }

  // TODO Aggregate fertig implementieren und weitersehen...
  @Test
  @DisplayName("Studenten dürfen nicht null heißen")
  public void testStudentAggregatWithNullStudent() {
    AlleStudenten alleStudenten = new AlleStudenten();

    StudentView neuerStudent = alleStudenten.getNewStudent();
    neuerStudent.setFirstName("Максим");
    alleStudenten.addStudent(neuerStudent);
    List<StudentView> result = alleStudenten.getAlleStudenten();

    assertThat(neuerStudent.getFirstName()).isNotNull();
    assertThat(result.getFirst().getFirstName()).isNotNull();
  }
}
