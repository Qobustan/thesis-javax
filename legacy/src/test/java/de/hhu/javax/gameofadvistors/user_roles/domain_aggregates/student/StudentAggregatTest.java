package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student;

import static de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.object_creators.StudentObjectCreator.createStandardStudent;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class StudentAggregatTest {

  @Test
  @DisplayName("Ein Student kann nicht ohne Namen erstellt werden")
  void student_cannot_be_created_without_getId() {

    assertThrows(NullPointerException.class, () -> new Student(null, null));
  }

  @Test
  @DisplayName("Ein Student wird mit gültiger ID und Name korrekt initialisiert")
  void student_is_created_with_getId_and_name() {

    Student studentWithId = createStandardStudent(false);

    String[] nameZerlegt = studentWithId.getName().zerlegeName();

    assertEquals(1L, studentWithId.getId());
    assertEquals("Müsemma", nameZerlegt[0]);
    assertEquals("Nesr", nameZerlegt[1]);
  }

  @Test
  @DisplayName("changeName ändert den Namen eines Studenten")
  void change_name_updates_student_name() {
    Student student = createStandardStudent(false);
  }

  @Test
  @DisplayName("addInterest fügt ein Interest hinzu")
  void add_interest_adds_interest() {}

  @Test
  @DisplayName("addInterest fügt dasselbe Interest nicht doppelt hinzu")
  void add_interest_does_not_add_duplicates() {}

  @Test
  @DisplayName("addCompletedCourse fügt einen abgeschlossenen Kurs hinzu")
  void add_completed_course_adds_course() {}

  @Test
  @DisplayName("addCompletedCourse fügt denselben Kurs nicht doppelt hinzu")
  void add_completed_course_does_not_add_duplicates() {}
}
