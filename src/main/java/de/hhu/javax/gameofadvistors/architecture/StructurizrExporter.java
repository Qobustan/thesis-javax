package de.hhu.javax.gameofadvistors.architecture;

import com.structurizr.Workspace;
import com.structurizr.export.Diagram;
import com.structurizr.export.plantuml.C4PlantUMLExporter;
import java.util.Collection;

/**
 * Utility class for exporting Structurizr workspace to various formats.
 *
 * <p>This class provides methods to export the architecture documentation to formats like PlantUML,
 * which can be rendered into diagrams.
 *
 * <p>Example usage:
 *
 * <pre>{@code
 * Workspace workspace = StructurizrWorkspace.create();
 * String plantUML = StructurizrExporter.toPlantUML(workspace);
 * System.out.println(plantUML);
 * }</pre>
 */
public final class StructurizrExporter {

  private StructurizrExporter() {
    // Utility class
  }

  /**
   * Exports the workspace to PlantUML format.
   *
   * @param workspace the Structurizr workspace to export
   * @return a String containing all PlantUML diagrams separated by newlines
   */
  public static String toPlantUML(Workspace workspace) {
    C4PlantUMLExporter exporter = new C4PlantUMLExporter();
    Collection<Diagram> diagrams = exporter.export(workspace);

    StringBuilder result = new StringBuilder();
    for (Diagram diagram : diagrams) {
      result.append("=== ").append(diagram.getKey()).append(" ===\n");
      result.append(diagram.getDefinition()).append("\n\n");
    }

    return result.toString();
  }

  /**
   * Prints all PlantUML diagrams from the workspace to standard output.
   *
   * @param workspace the Structurizr workspace to export
   */
  public static void printPlantUML(Workspace workspace) {
    System.out.println(toPlantUML(workspace));
  }

  /**
   * Example main method demonstrating how to export the Game of Advisors architecture. Run with:
   * {@code ./gradlew run --args="export-architecture"}
   *
   * @param args command line arguments (not used)
   */
  public static void main(String[] args) {
    Workspace workspace = StructurizrWorkspace.create();

    System.out.println("Exporting Game of Advisors Architecture to PlantUML...");
    System.out.println("=".repeat(80));
    System.out.println();

    printPlantUML(workspace);

    System.out.println("=".repeat(80));
    System.out.println("Export complete. Copy the PlantUML code above to https://plantuml.com/");
  }
}
