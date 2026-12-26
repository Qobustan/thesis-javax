package de.hhu.javax.gameofadvistors.tests;

import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.platform.suite.api.IncludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;

/**
 * Diese Klasse vereinfacht die Testausführung: Das Ausführen dieser Klasse reicht, um alle Tests
 * aus allen Testklassen erfolgreich auszuführen, ohne jede einzelne Klasse einzeln aufrufen zu
 * müssen.
 */
@Suite
@SelectPackages("de.hhu.javax.gameofadvistors")
@IncludeClassNamePatterns(".*Test.*")
@ExtendWith(TestClassLoggingExtension.class)
public final class AllTestsSuite {

  private static final Logger LOGGER = Logger.getLogger(AllTestsSuite.class.getName());

  private AllTestsSuite() {
    LOGGER.log(
        Level.INFO, "=== Instanz der zentralen Testausführungsklasse erfolgreich erstellt ===");
  }

  static {
    LOGGER.log(Level.INFO, "=== Testausführung erfolgreich gestartet ===");
  }
}
