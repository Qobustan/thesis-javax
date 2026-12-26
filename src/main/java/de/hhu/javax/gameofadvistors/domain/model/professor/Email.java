package de.hhu.javax.gameofadvistors.domain.model.professor;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMemberObjectInterface;
import jakarta.validation.constraints.NotBlank;
import java.util.Objects;
import java.util.regex.Pattern;

/** Value object representing an email address. */
@AggregateMember
@AggregateMemberObjectInterface(forArchUnit = true)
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
