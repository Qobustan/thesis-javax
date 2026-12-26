package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor;

import jakarta.validation.constraints.NotBlank;
import java.util.Objects;

/** Value object representing a web link with URL and display text. */
@Deprecated(forRemoval = true)
public record WebLink(@NotBlank String url, @NotBlank String displayText) {

  public WebLink {
    Objects.requireNonNull(url, "URL must not be null");
    Objects.requireNonNull(displayText, "Display text must not be null");
    if (url.isBlank()) {
      throw new IllegalArgumentException("URL must not be blank");
    }
    if (displayText.isBlank()) {
      throw new IllegalArgumentException("Display text must not be blank");
    }
  }
}
