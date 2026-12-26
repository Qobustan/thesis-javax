package de.hhu.javax.gameofadvistors.domain.model.professor;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMemberObjectInterface;
import jakarta.validation.constraints.NotBlank;
import java.util.Objects;

/** Value object representing a subject area tag (Fachgebiet). */
@AggregateMember
@AggregateMemberObjectInterface(forArchUnit = true)
public record SubjectTag(@NotBlank String value) {

  public SubjectTag {
    Objects.requireNonNull(value, "Subject tag must not be null");
    if (value.isBlank()) {
      throw new IllegalArgumentException("Subject tag must not be blank");
    }
  }
}
