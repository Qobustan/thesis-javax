package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources;

/** Value object representing a tag. */
@Deprecated(forRemoval = true)
public record Tag(String value) {

  public Tag {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Tag darf nicht leer sein");
    }
  }
}
