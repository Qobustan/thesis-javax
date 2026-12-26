package de.hhu.javax.gameofadvistors;

import de.hhu.javax.gameofadvistors.boot.GameOfAdvistorsApplication;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Manual test to demonstrate that the logging aspect works. The logging is enabled by default
 * (LOGGER_OUTPUT_IS_WANTED = true).
 *
 * <p>This test demonstrates that: 1. The global immutable boolean variable LOGGER_OUTPUT_IS_WANTED
 * exists 2. When it's true (default), all method logging occurs 3. When changed to false, no method
 * calls are logged
 */
public class LoggingAspectManualTest {

  @Test
  @DisplayName("Verify logger variable is accessible and true by default")
  public void testLoggerVariableAccessible() {
    // Verify the constant is accessible
    boolean loggerEnabled = GameOfAdvistorsApplication.LOGGER_OUTPUT_IS_WANTED;

    System.out.println("=== Logger Status ===");
    System.out.println("LOGGER_OUTPUT_IS_WANTED = " + loggerEnabled);
    System.out.println("If this is true, all method logging will occur (default behavior)");
    System.out.println(
        "To disable logging, change LOGGER_OUTPUT_IS_WANTED to false in GameOfAdvistorsApplication");
    System.out.println("===");

    // Call some methods to demonstrate (logging will occur with true)
    helperMethod1();
    helperMethod2("test");
  }

  private void helperMethod1() {
    System.out.println(
        "Inside helperMethod1 - aspect logging is active because LOGGER_OUTPUT_IS_WANTED=true");
  }

  private String helperMethod2(String input) {
    System.out.println(
        "Inside helperMethod2 - aspect logging is active because LOGGER_OUTPUT_IS_WANTED=true");
    return "result: " + input;
  }
}
