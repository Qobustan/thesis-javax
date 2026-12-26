package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @deprecated This class has been moved to
 *     de.hhu.javax.gameofadvistors.domain.model.professor.Professor as part of the Onion
 *     Architecture refactoring.
 */
@Deprecated
class Professor implements ProfessorView {

  private static final Logger LOGGER = Logger.getLogger(Professor.class.getName());

  @NotBlank(message = "Vorname ist erforderlich")
  private String firstName;

  @NotBlank(message = "Vorname ist erforderlich")
  private String name;

  private Professor() {
    LOGGER.log(Level.INFO, "Eine neue Studenteninstanz wurde erstellt!");
  }

  @NotNull
  static Professor createNewProfessor() {
    return new Professor();
  }
}
