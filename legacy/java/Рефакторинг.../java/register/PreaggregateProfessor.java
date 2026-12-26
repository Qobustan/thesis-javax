package de.hhu.javax.gameofadvistors.authentification.register;

import static java.util.logging.Level.FINEST;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import jakarta.validation.constraints.FutureOrPresent;
import java.util.logging.Logger;

/**
 * @deprecated Use Professor aggregate directly with factory methods instead. This class is kept for
 *     backward compatibility and will be removed in a future release.
 */
@Deprecated(forRemoval = true)
@FutureOrPresent
@LazyResource
public class PreaggregateProfessor {

  private static final Logger LOGGER = Logger.getLogger(PreaggregateProfessor.class.getName());

  public PreaggregateProfessor() {
    LOGGER.log(FINEST, "PreaggregateProfessor()");
  }
}
