package de.hhu.javax.gameofadvistors.application;

import static org.assertj.core.api.Fail.fail;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.hhu.javax.gameofadvistors.boot.FlowGenerator;
import de.hhu.javax.gameofadvistors.boot.GameOfAdvistorsApplication;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.thymeleaf.TemplateEngine;

@SpringBootTest(classes = GameOfAdvistorsApplication.class)
@ActiveProfiles("test")
public class GameOfAdvistorsApplicationTests {

  private static final Logger LOGGER =
      Logger.getLogger(GameOfAdvistorsApplicationTests.class.getName());

  @Test
  @DisplayName("Die Spring-Web Anwendung wird ordnungsgemäß geladen.")
  void contextLoads() {
    LOGGER.log(Level.INFO, "de.hhu.javax.gameofadvistors - Kontext wurde geladen!");
  }

  @Test
  @DisplayName("Ein Logger darf nicht null sein!")
  void testGetLoggerNotNull() {
    assertNotNull(GameOfAdvistorsApplication.getLogger());
  }

  @Test
  @DisplayName("Logger output variable should be accessible")
  void testLoggerOutputVariableIsAccessible() {
    // The logger output variable is now immutable (final)
    // We just verify it's accessible
    boolean loggerOutput = GameOfAdvistorsApplication.LOGGER_OUTPUT_IS_WANTED;
    assertTrue(loggerOutput, "Logger output should be true to enable method logging");
  }

  @Test
  void testFlowGeneratorEnabledSetterAndGetter() {
    GameOfAdvistorsApplication app = new GameOfAdvistorsApplication();
    assertFalse(app.isFlowGeneratorEnabled());
    app.setFlowGeneratorEnabled(true);
    assertTrue(app.isFlowGeneratorEnabled());
  }

  @Test
  @SuppressWarnings("all")
  void testRunFlowGeneratorLambdaExecutesWhenEnabled() {
    class DummyFlowGenerator extends FlowGenerator {
      boolean wasCalled = false;

      public DummyFlowGenerator(TemplateEngine templateEngine, ApplicationContext context) {
        super(templateEngine, context);
      }

      @Override
      public void generateFlowDiagram() {
        wasCalled = true;
      }
    }
    DummyFlowGenerator generator = new DummyFlowGenerator(null, null);

    GameOfAdvistorsApplication app = new GameOfAdvistorsApplication();
    app.setFlowGeneratorEnabled(true);

    ApplicationRunner runner = app.runFlowGenerator(generator);
    try {
      runner.run(null);
    } catch (Exception e) {
      fail("Should not throw", e);
    }
    assertTrue(generator.wasCalled, "FlowGenerator should be called if enabled");
  }

  @Test
  @SuppressWarnings("all")
  void testRunFlowGeneratorLambdaDoesNotExecuteWhenDisabled() {
    class DummyFlowGenerator extends FlowGenerator {
      boolean wasCalled = false;

      public DummyFlowGenerator(TemplateEngine templateEngine, ApplicationContext context) {
        super(templateEngine, context);
      }

      @Override
      public void generateFlowDiagram() {
        wasCalled = true;
      }
    }
    DummyFlowGenerator generator = new DummyFlowGenerator(null, null);

    GameOfAdvistorsApplication app = new GameOfAdvistorsApplication();
    app.setFlowGeneratorEnabled(false);

    ApplicationRunner runner = app.runFlowGenerator(generator);
    try {
      runner.run(null);
    } catch (Exception e) {
      fail("Should not throw", e);
    }
    assertFalse(generator.wasCalled, "FlowGenerator should NOT be called if disabled");
  }
}
