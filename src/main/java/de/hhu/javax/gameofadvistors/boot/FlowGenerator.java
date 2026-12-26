package de.hhu.javax.gameofadvistors.boot;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import jakarta.validation.constraints.FutureOrPresent;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Component
@ControllerAdvice
@Legacy(forRemoval = false)
@FutureOrPresent
@SuppressWarnings("all")
public class FlowGenerator {

  private final TemplateEngine templateEngine;
  private final ApplicationContext context;

  public FlowGenerator(TemplateEngine templateEngine, ApplicationContext context) {
    this.templateEngine = templateEngine;
    this.context = context;
  }

  public void generateFlowDiagram() throws Exception {
    System.out.println("Generiere ein Flussdiagramm über den Programmablauf...");

    Map<String, String> templateHtml = renderAllTemplates();
    Map<String, Set<String>> templateLinks = extractLinks(templateHtml);
    Map<String, String> urlToController = scanControllers();

    writePlantUml(templateLinks, urlToController);

    System.out.println("Diagramm wurde als flow.puml gespeichert");
  }

  public Map<String, String> renderAllTemplates() throws IOException {
    Map<String, String> result = new HashMap<>();

    Path templatesDir = Paths.get("src/main/resources/templates");
    Files.walk(templatesDir)
        .filter(p -> p.toString().endsWith(".html"))
        .forEach(
            path -> {
              String name = templatesDir.relativize(path).toString();
              name = name.replace("\\", "/").replace(".html", "");

              try {
                Context ctx = new Context();
                String html = templateEngine.process(name, ctx);
                result.put(name, html);
              } catch (Exception e) {
                System.err.println("Fehler beim Rendern der Datei: " + name);
              }
            });

    return result;
  }

  public Map<String, Set<String>> extractLinks(Map<String, String> templates) {
    Map<String, Set<String>> result = new HashMap<>();

    for (var entry : templates.entrySet()) {
      String templateName = entry.getKey();
      String html = entry.getValue();

      Document doc = Jsoup.parse(html);

      Set<String> links = new HashSet<>();

      doc.select("a[href]").forEach(a -> links.add(a.attr("href")));
      doc.select("form[action]").forEach(f -> links.add(f.attr("action")));
      doc.select("button[formaction]").forEach(b -> links.add(b.attr("formaction")));

      result.put(templateName, links);
    }

    return result;
  }

  public Map<String, String> scanControllers() {
    Map<String, String> result = new HashMap<>();

    for (String beanName : context.getBeanDefinitionNames()) {
      Object bean = context.getBean(beanName);
      Class<?> clazz = bean.getClass();

      Class<?> userClass = clazz.getSuperclass();
      if (userClass == Object.class) {
        userClass = clazz;
      }

      String[] classPaths = new String[] {""};
      if (userClass.isAnnotationPresent(RequestMapping.class)) {
        String[] cp = userClass.getAnnotation(RequestMapping.class).value();
        if (cp.length > 0) {
          classPaths = cp;
        }
      }

      for (Method m : userClass.getDeclaredMethods()) {

        if (m.isAnnotationPresent(GetMapping.class)) {
          String[] methodPaths = m.getAnnotation(GetMapping.class).value();
          if (methodPaths.length == 0) methodPaths = new String[] {""};
          putCombinedPaths(result, classPaths, methodPaths, userClass, m);
        }

        if (m.isAnnotationPresent(PostMapping.class)) {
          String[] methodPaths = m.getAnnotation(PostMapping.class).value();
          if (methodPaths.length == 0) methodPaths = new String[] {""};
          putCombinedPaths(result, classPaths, methodPaths, userClass, m);
        }

        // allgemeines @RequestMapping
        if (m.isAnnotationPresent(RequestMapping.class)) {
          String[] methodPaths = m.getAnnotation(RequestMapping.class).value();
          if (methodPaths.length == 0) methodPaths = new String[] {""};
          putCombinedPaths(result, classPaths, methodPaths, userClass, m);
        }
      }
    }

    return result;
  }

  public void putCombinedPaths(
      Map<String, String> result,
      String[] classPaths,
      String[] methodPaths,
      Class<?> clazz,
      Method m) {

    for (String cp : classPaths) {
      for (String mp : methodPaths) {
        String full = normalizePath(cp) + normalizePath(mp);
        result.put(full, clazz.getSimpleName() + "." + m.getName());
      }
    }
  }

  public String normalizePath(String p) {
    if (p == null || p.isBlank()) return "";
    if (!p.startsWith("/")) p = "/" + p;
    if (p.endsWith("/")) p = p.substring(0, p.length() - 1);
    return p;
  }

  public void writePlantUml(
      Map<String, Set<String>> templateLinks, Map<String, String> urlToController)
      throws IOException {

    StringBuilder sb = new StringBuilder();
    sb.append("@startuml\n");
    sb.append("skinparam arrowColor #3366cc\n");
    sb.append("skinparam nodeStyle round\n");

    for (var entry : templateLinks.entrySet()) {
      String template = entry.getKey();
      for (String link : entry.getValue()) {

        String controller = urlToController.getOrDefault(link, "(unknown)");

        sb.append("\"")
            .append(template)
            .append("\" --> \"")
            .append(controller)
            .append("\" : ")
            .append(link)
            .append("\n");
      }
    }

    sb.append("@enduml\n");

    Files.writeString(Paths.get("flow.puml"), sb.toString());
  }
}
