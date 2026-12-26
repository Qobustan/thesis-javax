package de.hhu.javax.gameofadvistors.tests;

import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class TestClassLoggingExtension implements BeforeAllCallback {

  private static final Logger LOGGER = Logger.getLogger(TestClassLoggingExtension.class.getName());

  @Override
  public void beforeAll(ExtensionContext context) {
    LOGGER.log(
        Level.INFO, ">>> Starte Tests in Klasse: " + context.getRequiredTestClass().getName());
  }
}
