package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** Value object representing a student's name. */
@Deprecated(forRemoval = true)
public record Name(
    @NotNull @NotBlank(message = "Vorname ist erforderlich!") String firstName,
    @NotNull @NotBlank(message = "Nachname ist erforderlich!") String lastName) {

  public String[] zerlegeName() {
    return new String[] {firstName, lastName};
  }
}
