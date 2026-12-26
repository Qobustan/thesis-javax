package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student;

import jakarta.validation.constraints.NotNull;

@Deprecated(forRemoval = true)
public interface StudentView {
  String getFirstName();

  void setFirstName(@NotNull String firstName);
}
