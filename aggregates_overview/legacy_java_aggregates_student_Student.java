package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.logging.Level;
import java.util.logging.Logger;

@Deprecated(forRemoval = true)
class Student implements StudentView {

  private static final Logger LOGGER = Logger.getLogger(Student.class.getName());

  @NotBlank(message = "Vorname ist erforderlich")
  @NotNull
  private String firstName;

  @NotNull
  @NotBlank(message = "Nachname ist erforderlich")
  private String lastName;

  private Student() {
    LOGGER.log(Level.INFO, "Eine neue Studenteninstanz wurde erstellt!");
  }

  @NotNull
  static Student createNewStudent() {
    return new Student();
  }

  @Override
  @NotNull
  public String getFirstName() {
    return firstName;
  }

  @Override
  @NotNull
  public void setFirstName(@NotNull String firstName) {
    this.firstName = firstName;
  }
}
