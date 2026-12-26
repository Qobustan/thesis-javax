package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.object_creators;

import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.Student;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources.Name;

public class StudentObjectCreator {
  public static Student createNewStudent(Long id, String vorname, String nachname) {
    Name name = new Name(vorname, nachname);
    @SuppressWarnings("inline")
    Student student = new Student(id, name);
    /*
       Hier könnte potenziell noch Konfigurationscode folgen -> daher kein inline
    */
    return student;
  }

  public static Student createStandardStudent(boolean idNull) {
    String vorname = "Müsemma";
    String nachname = "Nesr";
    if (idNull) {
      return createNewStudent(null, vorname, nachname);
    } else {
      return createNewStudent(1L, vorname, nachname);
    }
  }
}
