package de.hhu.javax.gameofadvistors.boot;

import static org.assertj.core.api.Assertions.assertThat;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.UnmappedController;
import de.hhu.javax.gameofadvistors.test_annotations.ReservedForFuture;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import jdk.jfr.Experimental;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.context.ApplicationContext;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@ToBeClarified
@ReservedForFuture
@Legacy(forRemoval = false)
@Experimental
@UnmappedController
@SuppressWarnings("all")
public class FlowGeneratorTest {

  @Test
  void testScanControllersHandlesEmptyRequestMappingValue() {
    NoValueMappingControllers.NoValueMappingController bean =
        new NoValueMappingControllers.NoValueMappingController();
    ApplicationContext ctx = Mockito.mock(ApplicationContext.class);
    Mockito.when(ctx.getBeanDefinitionNames()).thenReturn(new String[] {"nv"});
    Mockito.when(ctx.getBean("nv")).thenReturn(bean);

    FlowGenerator fg = new FlowGenerator(Mockito.mock(TemplateEngine.class), ctx);
    Map<String, String> res = fg.scanControllers();
    assertThat(res).containsKey("/nv");
  }

  @Test
  void testScanControllersHandlesUserClassIsObject() {
    DummyControllers.NoSuperClassDummyController bean =
        new DummyControllers.NoSuperClassDummyController();
    ApplicationContext ctx = Mockito.mock(ApplicationContext.class);
    Mockito.when(ctx.getBeanDefinitionNames()).thenReturn(new String[] {"nosuper"});
    Mockito.when(ctx.getBean("nosuper")).thenReturn(bean);

    FlowGenerator fg = new FlowGenerator(Mockito.mock(TemplateEngine.class), ctx);
    Map<String, String> res = fg.scanControllers();

    // Mapped path muss auftauchen
    assertThat(res).containsKey("/nsc");
  }

  @Test
  void testScanControllersCoversAllAnnotationBranches() {
    DummyControllers.DummyController bean = new DummyControllers.DummyController();
    ApplicationContext ctx = Mockito.mock(ApplicationContext.class);
    Mockito.when(ctx.getBeanDefinitionNames()).thenReturn(new String[] {"dummy"});
    Mockito.when(ctx.getBean("dummy")).thenReturn(bean);

    FlowGenerator fg = new FlowGenerator(Mockito.mock(TemplateEngine.class), ctx);
    Map<String, String> res = fg.scanControllers();

    assertThat(res).containsEntry("/class/get", "DummyController.m1");
    assertThat(res).containsEntry("/class/post", "DummyController.m2");
    assertThat(res).containsEntry("/class/req", "DummyController.m3");
  }

  @Test
  void testRenderAllTemplatesPrintsErrorOnException() throws Exception {
    Path templateDir = Paths.get("src/main/resources/templates");
    Files.createDirectories(templateDir);
    Path htmlFile = templateDir.resolve("templates/error.html");
    Files.createDirectories(htmlFile.getParent());
    Files.writeString(htmlFile, "<html><body>Fehler</body></html>");
    TemplateEngine engine = Mockito.mock(TemplateEngine.class);
    Mockito.when(engine.process(Mockito.anyString(), Mockito.any(Context.class)))
        .thenThrow(new RuntimeException("FAKE_ERROR!"));
    ApplicationContext ctx = Mockito.mock(ApplicationContext.class);
    FlowGenerator fg = new FlowGenerator(engine, ctx);

    ByteArrayOutputStream errContent = new ByteArrayOutputStream();
    PrintStream origErr = System.err;
    System.setErr(new PrintStream(errContent));
    try {
      fg.renderAllTemplates();
      assertThat(errContent.toString()).contains("Fehler beim Rendern der Datei: error");
    } finally {
      System.setErr(origErr);
      Files.deleteIfExists(htmlFile);
      Files.deleteIfExists(htmlFile.getParent());
    }
  }

  @Test
  void testRenderAllTemplatesGivesNonEmptyMapForExistingHtmlFile() throws IOException {
    // Vorbereiten: Dummy-Template anlegen
    Path templateDir = Paths.get("src/main/resources/templates");
    Files.createDirectories(templateDir);
    Path htmlFile = templateDir.resolve("testtemplate.html");
    Files.writeString(htmlFile, "<html><body>Hi</body></html>");

    try {
      // Mock TemplateEngine, gibt immer "PROCESSED" zurück
      TemplateEngine engine = Mockito.mock(TemplateEngine.class);
      Mockito.when(engine.process(Mockito.anyString(), Mockito.any(Context.class)))
          .thenReturn("<html><body>PROCESSED</body></html>");
      ApplicationContext ctx = Mockito.mock(ApplicationContext.class);

      FlowGenerator fg = new FlowGenerator(engine, ctx);
      Map<String, String> res = fg.renderAllTemplates();
      // Der Name wird ohne .html und ggf. Slash gemappt (siehe Originalcode)
      assertThat(res).isNotEmpty();
      assertThat(res).containsKey("testtemplate");
      assertThat(res.get("testtemplate")).contains("PROCESSED");
    } finally {
      Files.deleteIfExists(htmlFile); // Aufräumen
    }
  }

  @Test
  void testNormalizePath() {
    FlowGenerator fg =
        new FlowGenerator(
            Mockito.mock(TemplateEngine.class), Mockito.mock(ApplicationContext.class));

    assertThat(fg.normalizePath(null)).isEqualTo("");
    assertThat(fg.normalizePath("")).isEqualTo("");
    assertThat(fg.normalizePath("/")).isEqualTo("");
    assertThat(fg.normalizePath("/foo/")).isEqualTo("/foo");
    assertThat(fg.normalizePath("foo/")).isEqualTo("/foo");
    assertThat(fg.normalizePath("foo")).isEqualTo("/foo");
    assertThat(fg.normalizePath("/foo")).isEqualTo("/foo");
    assertThat(fg.normalizePath("/foo/bar/")).isEqualTo("/foo/bar");
  }

  @Test
  void testPutCombinedPaths() {
    FlowGenerator fg =
        new FlowGenerator(
            Mockito.mock(TemplateEngine.class), Mockito.mock(ApplicationContext.class));
    Map<String, String> result = new HashMap<>();
    String[] classPaths = {"/foo"};
    String[] methodPaths = {"/bar"};
    fg.putCombinedPaths(result, classPaths, methodPaths, this.getClass(), getDummyMethod());
    assertThat(result).containsKey("/foo/bar");
  }

  private Method getDummyMethod() {
    try {
      return this.getClass().getDeclaredMethod("getDummyMethod");
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  @Test
  void testExtractLinks() {
    FlowGenerator fg =
        new FlowGenerator(
            Mockito.mock(TemplateEngine.class), Mockito.mock(ApplicationContext.class));
    Map<String, String> templates = new HashMap<>();
    String html =
        "<html><body>"
            + "<a href=\"/foo\">link</a>"
            + "<form action=\"/bar\"></form>"
            + "<button formaction=\"/baz\"></button>"
            + "</body></html>";
    templates.put("template", html);
    Map<String, Set<String>> links = fg.extractLinks(templates);
    assertThat(links.get("template")).contains("/foo", "/bar", "/baz");
  }

  @Test
  @SuppressWarnings("all")
  void testRenderAllTemplatesWithNoTemplates() throws Exception {
    // Mock TemplateEngine - keine Exception aber auch kein echtes Rendern
    TemplateEngine mockEngine = Mockito.mock(TemplateEngine.class);
    ApplicationContext mockCtx = Mockito.mock(ApplicationContext.class);

    // Täusche ein leeres Template-Verzeichnis vor:
    Path tmp = Files.createTempDirectory("empty-templates");
    Path origTemplates = Paths.get("src/main/resources/templates");
    // Temporär umbenennen
    boolean moved = false;
    if (Files.exists(origTemplates)) {
      Files.move(origTemplates, origTemplates.resolveSibling("templates_backup"));
      moved = true;
    }
    Files.createDirectory(origTemplates);

    try {
      FlowGenerator fg = new FlowGenerator(mockEngine, mockCtx);
      Map<String, String> rendered = fg.renderAllTemplates();
      assertThat(rendered).isEmpty();
    } finally {
      // Aufräumen/Restore
      Files.delete(origTemplates);
      if (moved) {
        Files.move(origTemplates.resolveSibling("templates_backup"), origTemplates);
      }
      tmp.toFile().delete();
    }
  }

  @Test
  void testScanControllersHandlesNoBeans() {
    ApplicationContext ctx = Mockito.mock(ApplicationContext.class);
    Mockito.when(ctx.getBeanDefinitionNames()).thenReturn(new String[] {});
    FlowGenerator fg = new FlowGenerator(Mockito.mock(TemplateEngine.class), ctx);

    Map<String, String> mapping = fg.scanControllers();
    assertThat(mapping).isEmpty();
  }

  @Test
  void testWritePlantUml() throws Exception {
    FlowGenerator fg =
        new FlowGenerator(
            Mockito.mock(TemplateEngine.class), Mockito.mock(ApplicationContext.class));
    Map<String, Set<String>> templateLinks = Map.of("home", Set.of("/foo"));
    Map<String, String> urlToController = Map.of("/foo", "MyController.home");

    Path puMLPath = Paths.get("flow.puml");
    try {
      if (Files.exists(puMLPath)) Files.delete(puMLPath);
      fg.writePlantUml(templateLinks, urlToController);
      assertThat(Files.exists(puMLPath)).isTrue();
      String content = Files.readString(puMLPath);
      assertThat(content)
          .contains("@startuml", "\"home\" --> \"MyController.home\" : /foo", "@enduml");
    } finally {
      Files.deleteIfExists(puMLPath);
    }
  }

  @Test
  void testGenerateFlowDiagramMinimalMocks() throws Exception {
    TemplateEngine engine = Mockito.mock(TemplateEngine.class);
    ApplicationContext ctx = Mockito.mock(ApplicationContext.class);

    // "Leere" TemplateMap etc. sicherstellen
    FlowGenerator fg = Mockito.spy(new FlowGenerator(engine, ctx));
    Mockito.doReturn(Map.of("tmp", "<a href='/x'>x</a>")).when(fg).renderAllTemplates();
    Mockito.doReturn(Map.of("tmp", Set.of("/x"))).when(fg).extractLinks(Mockito.anyMap());
    Mockito.doReturn(Map.of("/x", "C.m")).when(fg).scanControllers();
    Mockito.doNothing().when(fg).writePlantUml(Mockito.anyMap(), Mockito.anyMap());

    fg.generateFlowDiagram();

    Mockito.verify(fg).writePlantUml(Map.of("tmp", Set.of("/x")), Map.of("/x", "C.m"));
  }
}
