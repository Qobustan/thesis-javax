package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources;

/**
 * @deprecated This class has been moved to de.hhu.javax.gameofadvistors.domain.model.student.Tag as
 *     part of the Onion Architecture refactoring.
 */
@Deprecated
public record Tag(String value) {

  public Tag {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Tag darf nicht leer sein");
    }
  }
}
