package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student;

import static de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.Student.createNewStudent;

import jakarta.validation.constraints.NotNull;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Deprecated(forRemoval = true)
public class AlleStudenten {

  private static final Logger LOGGER = Logger.getLogger(AlleStudenten.class.getName());

  private LinkedList<Student> alleStudenten = new LinkedList<>();

  public AlleStudenten() {
    LOGGER.log(Level.INFO, "Anfrage nach allen Studenten eingegangen!");
  }

  public List<StudentView> getAlleStudenten() {
    return Collections.unmodifiableList(alleStudenten);
  }

  public void addStudent(@NotNull StudentView neuerStudent) {
    alleStudenten.add((Student) neuerStudent);
  }

  @NotNull
  public StudentView getNewStudent() {
    return createNewStudent();
  }

  @NotNull
  public String getFirstName(@NotNull StudentView student) {
    return student.getFirstName();
  }
}
