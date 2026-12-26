package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor;

import static de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor.Professor.createNewProfessor;

import jakarta.validation.constraints.NotNull;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @deprecated This class has been moved to
 *     de.hhu.javax.gameofadvistors.domain.model.professor.AlleProfessoren as part of the Onion
 *     Architecture refactoring.
 */
@Deprecated
public class AlleProfessoren {

  private static final Logger LOGGER = Logger.getLogger(AlleProfessoren.class.getName());

  private LinkedList<Professor> alleProfessoren = new LinkedList<>();

  public AlleProfessoren() {
    LOGGER.log(Level.INFO, "Anfrage nach allen Professoren eingegangen!");
  }

  public void addProfessor(ProfessorView professor) {
    alleProfessoren.add((Professor) professor);
  }

  @NotNull
  public ProfessorView getNewProfessor() {
    return createNewProfessor();
  }

  public List<ProfessorView> getAlleProfessoren() {
    return Collections.unmodifiableList(alleProfessoren);
  }
}
