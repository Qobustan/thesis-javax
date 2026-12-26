package de.hhu.javax.gameofadvistors.tests.generators;

import static org.assertj.core.api.Assertions.assertThat;

import de.hhu.javax.gameofadvistors.boot.FlowGenerator;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;
import org.thymeleaf.TemplateEngine;

@ToBeClarified
@Nested
@Deprecated(forRemoval = true)
@SuppressWarnings("all")
public class NestedFlowGenerator {

  @Test
  void testPrintsExpectedOutputDuringGenerateFlowDiagram() throws Exception {
    // Redirect System.out
    ByteArrayOutputStream outContent = new ByteArrayOutputStream();
    PrintStream origOut = System.out;
    System.setOut(new PrintStream(outContent));
    try {
      TemplateEngine engine = Mockito.mock(TemplateEngine.class);
      ApplicationContext ctx = Mockito.mock(ApplicationContext.class);

      FlowGenerator fg = Mockito.spy(new FlowGenerator(engine, ctx));
      Mockito.doReturn(Collections.emptyMap()).when(fg).renderAllTemplates();
      Mockito.doReturn(Collections.emptyMap()).when(fg).extractLinks(Mockito.anyMap());
      Mockito.doReturn(Collections.emptyMap()).when(fg).scanControllers();
      Mockito.doNothing().when(fg).writePlantUml(Mockito.anyMap(), Mockito.anyMap());

      fg.generateFlowDiagram();
      String output = outContent.toString();

      assertThat(output).contains("Generiere ein Flussdiagramm über den Programmablauf...");
      assertThat(output).contains("Diagramm wurde als flow.puml gespeichert");
    } finally {
      System.setOut(origOut);
    }
  }
}
