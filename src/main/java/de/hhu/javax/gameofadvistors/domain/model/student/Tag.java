package de.hhu.javax.gameofadvistors.domain.model.student;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMemberObjectInterface;

@AggregateMember
@AggregateMemberObjectInterface(forArchUnit = true)
public record Tag(String value) {

  public Tag {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Tag darf nicht leer sein");
    }
  }
}
