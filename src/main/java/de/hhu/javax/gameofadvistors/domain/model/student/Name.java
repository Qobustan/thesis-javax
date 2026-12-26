package de.hhu.javax.gameofadvistors.domain.model.student;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMemberObjectInterface;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@AggregateMember
@AggregateMemberObjectInterface(forArchUnit = true)
public record Name(
    @NotNull @NotBlank(message = "Vorname ist erforderlich!") String firstName,
    @NotNull @NotBlank(message = "Nachname ist erforderlich!") String lastName) {

  public String[] zerlegeName() {
    return new String[] {firstName, lastName};
  }
}
