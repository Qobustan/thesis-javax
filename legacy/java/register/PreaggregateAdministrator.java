package de.hhu.javax.gameofadvistors.authentification.register;

import static java.util.logging.Level.FINEST;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import jakarta.validation.constraints.FutureOrPresent;
import java.util.logging.Logger;

@Deprecated(forRemoval = true)
@FutureOrPresent
@LazyResource
public class PreaggregateAdministrator {

  private static final Logger LOGGER = Logger.getLogger(PreaggregateAdministrator.class.getName());

  public PreaggregateAdministrator() {
    LOGGER.log(FINEST, "PreaggregateAdministrator()");
  }
}
