package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor;

import jakarta.validation.constraints.NotNull;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Aggregate for managing all professors. */
@Deprecated(forRemoval = true)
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
  public ProfessorView getNewProfessor(String firstName, String name) {
    return Professor.createNewProfessor(firstName, name);
  }

  public List<ProfessorView> getAlleProfessoren() {
    return Collections.unmodifiableList(alleProfessoren);
  }
}
