package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor;

import jakarta.validation.constraints.NotBlank;
import java.util.Objects;

/** Value object representing a subject area tag (Fachgebiet). */
@Deprecated(forRemoval = true)
public record SubjectTag(@NotBlank String value) {

  public SubjectTag {
    Objects.requireNonNull(value, "Subject tag must not be null");
    if (value.isBlank()) {
      throw new IllegalArgumentException("Subject tag must not be blank");
    }
  }
}
