package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ProfessorAggregatTest {

  @Test
  @DisplayName("Wenn es keine Professoren gibt, wird eine leere Liste zurückgegeben")
  public void testProfessorAggregat() {
    AlleProfessoren alleProfessoren = new AlleProfessoren();

    List<ProfessorView> result = alleProfessoren.getAlleProfessoren();

    assertNotNull(result);
    assertThat(result.size()).isEqualTo(0);
    assertThat(result.isEmpty());
  }

  @Test
  @DisplayName(
      "Wenn es nur einen Professor gibt, wird eine Liste mit nur diesem einen Professor zurückgegeben")
  public void testProfessorAggregatWithOneProfessor() {
    AlleProfessoren alleProfessoren = new AlleProfessoren();

    ProfessorView neuerProfessor = alleProfessoren.getNewProfessor("Max", "Mustermann");
    alleProfessoren.addProfessor(neuerProfessor);
    List<ProfessorView> result = alleProfessoren.getAlleProfessoren();

    assertNotNull(result);
    assertThat(result.size()).isEqualTo(1);
  }
}
