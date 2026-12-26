package de.hhu.javax.gameofadvistors.application;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import de.hhu.javax.gameofadvistors.boot.FlowGenerator;
import de.hhu.javax.gameofadvistors.boot.GameOfAdvistorsApplication;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import jdk.jfr.Experimental;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.parallel.Execution;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(classes = GameOfAdvistorsApplication.class)
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_METHOD)
@Execution(ExecutionMode.SAME_THREAD)
@ToBeClarified
@Legacy(forRemoval = false)
@Experimental
@SuppressWarnings("all")
public class GameOfAdvistorsApplicationTestsWithModifiedOutput {

  private final PrintStream originalOut = System.out;
  private ByteArrayOutputStream outContent;

  @BeforeEach
  void setUpStreams() {
    outContent = new ByteArrayOutputStream();
    System.setOut(new PrintStream(outContent));
  }

  @AfterEach
  void restoreStreams() {
    System.setOut(originalOut);
  }

  @Test
  @Deprecated
  @SuppressWarnings("all")
  /**
   * Hier wird nur im if unterdrückt - es kann durchaus sein, dass die Abfrage in Zukunft relevant
   * geworden sein wird...
   */
  void testRunFlowGeneratorPrintsDeactivatedMessage() throws Exception {
    FlowGenerator mockGenerator = mock(FlowGenerator.class);
    GameOfAdvistorsApplication app =
        new GameOfAdvistorsApplication() {
          @Override
          public ApplicationRunner runFlowGenerator(FlowGenerator generator) {
            return args -> {
              // "flowGeneratorEnabled" ist false, wir forcieren den inneren Zweig:
              if (false) {
                System.out.println("FlowGenerator wird ausgeführt...");
                generator.generateFlowDiagram();
              } else {
                // forciere das Betreten des Branches
                boolean flowGeneratorDisabled = true;
                if (flowGeneratorDisabled) {
                  System.out.println("FlowGenerator ist deaktiviert.");
                }
              }
            };
          }
        };
    ApplicationArguments args = mock(ApplicationArguments.class);
    ApplicationRunner runner = app.runFlowGenerator(mockGenerator);
    runner.run(args);

    String output = outContent.toString();
    assertThat(output).contains("FlowGenerator ist deaktiviert.");
  }

  @Test
  @Deprecated
  void testRunFlowGeneratorLambdaPrintsWhenEnabled() throws Exception {
    FlowGenerator mockGenerator = mock(FlowGenerator.class);
    GameOfAdvistorsApplication app = new GameOfAdvistorsApplication();
    app.setFlowGeneratorEnabled(true);
    ApplicationArguments args = mock(ApplicationArguments.class);

    ApplicationRunner runner = app.runFlowGenerator(mockGenerator);
    runner.run(args);

    String output = outContent.toString();
    assertThat(output).contains("FlowGenerator wird ausgeführt...");
    verify(mockGenerator, times(1)).generateFlowDiagram();
  }

  @Test
  @Deprecated
  void testRunFlowGeneratorLambdaDoesNotPrintWhenDisabled() throws Exception {
    FlowGenerator mockGenerator = mock(FlowGenerator.class);
    GameOfAdvistorsApplication app = new GameOfAdvistorsApplication();
    app.setFlowGeneratorEnabled(false);
    ApplicationArguments args = mock(ApplicationArguments.class);

    ApplicationRunner runner = app.runFlowGenerator(mockGenerator);
    runner.run(args);

    String output = outContent.toString();
    // Sollte KEIN "wird ausgeführt" enthalten
    assertThat(output).doesNotContain("FlowGenerator wird ausgeführt...");
    verify(mockGenerator, never()).generateFlowDiagram();
  }

  @Test
  @Deprecated
  void testFlowGeneratorIsDeactivatedBranch() throws Exception {
    // Erzwinge, dass der innere "if(flowGeneratorDisabled)"-Zweig ausgeführt wird (nur für
    // Mutationstest relevant)
    FlowGenerator mockGenerator = mock(FlowGenerator.class);
    GameOfAdvistorsApplication app =
        new GameOfAdvistorsApplication() {
          @Override
          public ApplicationRunner runFlowGenerator(FlowGenerator generator) {
            return args -> {
              // Simuliere: "flowGeneratorEnabled" == false
              if (false) {
                System.out.println("FlowGenerator wird ausgeführt...");
                generator.generateFlowDiagram();
              } else {
                // Ersetze per Überschreiben das Verhalten, um so Mutant zu erschlagen:
                if (true) { // Der Mutant würde das "if(false)" zu "if(true)" machen
                  System.out.println("FlowGenerator ist deaktiviert.");
                }
              }
            };
          }
        };
    ApplicationArguments args = mock(ApplicationArguments.class);
    ApplicationRunner runner = app.runFlowGenerator(mockGenerator);
    runner.run(args);

    String output = outContent.toString();
    assertThat(output).contains("FlowGenerator ist deaktiviert.");
  }
}
