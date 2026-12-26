package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor.resources;

import jakarta.validation.constraints.NotBlank;
import java.util.Objects;
import java.util.regex.Pattern;

/** Value object representing an email address. */
@Deprecated(forRemoval = true)
public record Email(@NotBlank String address) {

  private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

  public Email {
    Objects.requireNonNull(address, "Email address must not be null");
    if (address.isBlank()) {
      throw new IllegalArgumentException("Email address must not be blank");
    }
    // Validate email format with regex
    if (!EMAIL_PATTERN.matcher(address).matches()) {
      throw new IllegalArgumentException("Invalid email address format");
    }
  }
}
