package de.hhu.javax.gameofadvistors.domain.model.professor;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMemberObjectInterface;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Domain service for managing professors. This is a pure domain service without Spring annotations.
 */
@AggregateMemberObjectInterface(forArchUnit = true)
@FutureOrPresent
@SemiDocumented
@Future
@ToBeClarified
@SuppressWarnings("unused")
public class AlleProfessoren {

  private static final Logger LOGGER = Logger.getLogger(AlleProfessoren.class.getName());

  private final LinkedList<Professor> alleProfessoren = new LinkedList<>();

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
