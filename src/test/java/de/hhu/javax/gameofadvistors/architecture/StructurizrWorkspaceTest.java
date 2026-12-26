package de.hhu.javax.gameofadvistors.architecture;

import static org.junit.jupiter.api.Assertions.*;

import com.structurizr.Workspace;
import com.structurizr.model.Model;
import com.structurizr.model.SoftwareSystem;
import com.structurizr.view.ViewSet;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Test class for Structurizr workspace definition. Verifies that the workspace can be created and
 * contains the expected elements.
 */
class StructurizrWorkspaceTest {

  @Test
  @DisplayName("Structurizr workspace can be created successfully")
  void testWorkspaceCreation() {
    // When
    Workspace workspace = StructurizrWorkspace.create();

    // Then
    assertNotNull(workspace, "Workspace should not be null");
    assertEquals("Game of Advisors", workspace.getName());
    assertNotNull(workspace.getDescription());
    assertTrue(workspace.getDescription().contains("Programmierprojekt"));
  }

  @Test
  @DisplayName("Workspace contains the expected model elements")
  void testModelElements() {
    // Given
    Workspace workspace = StructurizrWorkspace.create();
    Model model = workspace.getModel();

    // Then
    assertEquals(3, model.getPeople().size(), "Should have 3 people (Student, Professor, Admin)");
    assertTrue(
        model.getSoftwareSystems().size() >= 3,
        "Should have at least 3 software systems (Game of Advisors, OAuth2, PostgreSQL)");

    // Verify Game of Advisors system exists
    SoftwareSystem gameOfAdvisors = model.getSoftwareSystemWithName("Game of Advisors");
    assertNotNull(gameOfAdvisors, "Game of Advisors system should exist");
    assertEquals(
        4,
        gameOfAdvisors.getContainers().size(),
        "Should have 4 containers (Web App, Domain, Application, Adapter layers)");
  }

  @Test
  @DisplayName("Workspace contains the expected views")
  void testViews() {
    // Given
    Workspace workspace = StructurizrWorkspace.create();
    ViewSet views = workspace.getViews();

    // Then
    assertEquals(1, views.getSystemContextViews().size(), "Should have 1 System Context view");
    assertEquals(1, views.getContainerViews().size(), "Should have 1 Container view");
  }

  @Test
  @DisplayName("System Context view includes all required elements")
  void testSystemContextView() {
    // Given
    Workspace workspace = StructurizrWorkspace.create();
    var contextView = workspace.getViews().getSystemContextViews().iterator().next();

    // Then
    assertNotNull(contextView, "System Context view should exist");
    assertEquals("SystemContext", contextView.getKey());
    assertNotNull(contextView.getDescription());
  }

  @Test
  @DisplayName("Container view includes all required elements")
  void testContainerView() {
    // Given
    Workspace workspace = StructurizrWorkspace.create();
    var containerView = workspace.getViews().getContainerViews().iterator().next();

    // Then
    assertNotNull(containerView, "Container view should exist");
    assertEquals("Containers", containerView.getKey());
    assertNotNull(containerView.getDescription());
    assertTrue(containerView.getDescription().contains("Onion-Architektur"));
  }

  @Test
  @DisplayName("External systems are properly tagged")
  void testExternalSystemTags() {
    // Given
    Workspace workspace = StructurizrWorkspace.create();
    Model model = workspace.getModel();

    // When
    SoftwareSystem oauth2 = model.getSoftwareSystemWithName("OAuth2 Provider");
    SoftwareSystem database = model.getSoftwareSystemWithName("PostgreSQL Database");

    // Then
    assertNotNull(oauth2, "OAuth2 Provider should exist");
    assertNotNull(database, "PostgreSQL Database should exist");
    assertTrue(oauth2.getTags().contains("External System"));
    assertTrue(database.getTags().contains("External System"));
  }
}
