package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources;

import jakarta.validation.constraints.NotNull;

/** Value object representing a student ID. */
@Deprecated(forRemoval = true)
public record StudentID(@NotNull String ID) {}
