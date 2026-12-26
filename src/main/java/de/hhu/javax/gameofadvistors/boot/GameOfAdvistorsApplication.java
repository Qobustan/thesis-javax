package de.hhu.javax.gameofadvistors.boot;

import de.hhu.javax.gameofadvistors.boot.annotations.SpringBootApplicationDictionary;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import java.util.logging.Logger;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplicationDictionary(otherSpringBootApplicationExists = false)
public class GameOfAdvistorsApplication {

  private static final Logger LOGGER = Logger.getLogger(GameOfAdvistorsApplication.class.getName());

  @SuppressWarnings("all")
  public static final boolean LOGGER_OUTPUT_IS_WANTED = true;

  private boolean flowGeneratorEnabled = false;

  /**
   * @param public, static Seit Java 25 sind die beiden Parameter "public" und "static" redundant.
   *     Da allerdings Spring ohne diese Parameter die main-Methode nicht erkennt, sind diese
   *     Parameter weiterhin erforderlich. Das ist die einzige Warnung, die hier unterdrückt wird.
   */
  @SuppressWarnings("all")
  public static void main(String[] args) {
    Logger.getAnonymousLogger().info("Starting Game Of Advisors");
    SpringApplication.run(GameOfAdvistorsApplication.class, args);
  }

  @LazyResource
  public static Logger getLogger() {
    return LOGGER;
  }

  @LazyResource
  public boolean isFlowGeneratorEnabled() {
    return flowGeneratorEnabled;
  }

  @LazyResource
  public void setFlowGeneratorEnabled(boolean flowGeneratorEnabled) {
    this.flowGeneratorEnabled = flowGeneratorEnabled;
  }

  @Bean
  @Legacy(forRemoval = false)
  @SuppressWarnings("all")
  /**
   * Ein Versuch ein Flussdiagramm als puml zu erzeugen, um den Überblick besser halten zu können.
   * Hat leider nicht ganz funktioniert; sei aber hier nur als Referenz für die Zukunft angegeben;
   * daher erstmal deprecated...
   */
  public ApplicationRunner runFlowGenerator(FlowGenerator generator) {
    return args -> {
      if (flowGeneratorEnabled) {
        System.out.println("FlowGenerator wird ausgeführt...");
        generator.generateFlowDiagram();
      }
    };
  }
}
