package de.hhu.javax.gameofadvistors.architecture;

import static org.junit.jupiter.api.Assertions.*;

import com.structurizr.Workspace;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test class for StructurizrExporter. Verifies that the workspace can be exported to various
 * formats.
 */
class StructurizrExporterTest {

  @Test
  @DisplayName("Can export workspace to PlantUML format")
  void testToPlantUML() {
    // Given
    Workspace workspace = StructurizrWorkspace.create();

    // When
    String plantUML = StructurizrExporter.toPlantUML(workspace);

    // Then
    assertNotNull(plantUML, "PlantUML export should not be null");
    assertFalse(plantUML.isEmpty(), "PlantUML export should not be empty");
    assertTrue(plantUML.contains("@startuml"), "Should contain PlantUML start marker");
    assertTrue(plantUML.contains("@enduml"), "Should contain PlantUML end marker");
  }

  @Test
  @DisplayName("PlantUML export contains system context diagram")
  void testPlantUMLContainsSystemContext() {
    // Given
    Workspace workspace = StructurizrWorkspace.create();

    // When
    String plantUML = StructurizrExporter.toPlantUML(workspace);

    // Then
    assertTrue(plantUML.contains("SystemContext"), "Should contain SystemContext diagram");
  }

  @Test
  @DisplayName("PlantUML export contains container diagram")
  void testPlantUMLContainsContainers() {
    // Given
    Workspace workspace = StructurizrWorkspace.create();

    // When
    String plantUML = StructurizrExporter.toPlantUML(workspace);

    // Then
    assertTrue(plantUML.contains("Containers"), "Should contain Containers diagram");
  }

  @Test
  @DisplayName("PlantUML export contains expected elements")
  void testPlantUMLContainsElements() {
    // Given
    Workspace workspace = StructurizrWorkspace.create();

    // When
    String plantUML = StructurizrExporter.toPlantUML(workspace);

    // Then
    assertTrue(plantUML.contains("Game of Advisors"), "Should mention Game of Advisors");
  }

  @Test
  @DisplayName("PrintPlantUML does not throw exception")
  void testPrintPlantUML() {
    // Given
    Workspace workspace = StructurizrWorkspace.create();

    // When & Then - should not throw
    assertDoesNotThrow(() -> StructurizrExporter.printPlantUML(workspace));
  }
}
