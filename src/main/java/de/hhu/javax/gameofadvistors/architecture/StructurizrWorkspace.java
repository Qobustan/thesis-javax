package de.hhu.javax.gameofadvistors.architecture;

import com.structurizr.Workspace;
import com.structurizr.model.Container;
import com.structurizr.model.Model;
import com.structurizr.model.Person;
import com.structurizr.model.SoftwareSystem;
import com.structurizr.view.ContainerView;
import com.structurizr.view.SystemContextView;
import com.structurizr.view.ViewSet;

/**
 * Structurizr workspace definition for the Game of Advisors application. This class defines the
 * architecture using the C4 model approach.
 *
 * <p>The architecture follows the Onion/Hexagonal Architecture pattern with:
 *
 * <ul>
 *   <li>Domain Layer - Core business logic and entities
 *   <li>Application Layer - Use cases and application services
 *   <li>Adapter Layer - Input adapters (Web Controllers) and Output adapters (Persistence)
 * </ul>
 */
public class StructurizrWorkspace {

  /**
   * Creates and returns the Structurizr workspace for the Game of Advisors application.
   *
   * @return the configured Workspace
   */
  public static Workspace create() {
    Workspace workspace =
        new Workspace(
            "Game of Advisors",
            "Ein System zur Verwaltung von Studierenden, Professoren und Abschlussarbeiten im Rahmen des Programmierprojekts.");

    Model model = workspace.getModel();

    // Define people/actors
    Person student =
        model.addPerson(
            "Student",
            "Ein Studierender, der sich für Abschlussarbeiten registriert und seine Daten verwaltet.");

    Person professor =
        model.addPerson(
            "Professor", "Ein Professor, der Abschlussarbeiten betreut und Studierende verwaltet.");

    Person admin =
        model.addPerson(
            "Administrator", "Ein Administrator, der das System verwaltet und konfiguriert.");

    // Define the software system
    SoftwareSystem gameOfAdvisors =
        model.addSoftwareSystem(
            "Game of Advisors",
            "Web-Anwendung zur Verwaltung von Studierenden, Professoren und Abschlussarbeiten.");

    student.uses(gameOfAdvisors, "Registriert sich, verwaltet persönliche Daten");
    professor.uses(gameOfAdvisors, "Verwaltet Studierende und Abschlussarbeiten");
    admin.uses(gameOfAdvisors, "Verwaltet das System");

    // Define external systems
    SoftwareSystem oauth2Provider =
        model.addSoftwareSystem(
            "OAuth2 Provider", "Externer OAuth2-Provider für die Authentifizierung.");
    oauth2Provider.addTags("External System");

    SoftwareSystem database =
        model.addSoftwareSystem(
            "PostgreSQL Database", "Speichert alle persistenten Daten der Anwendung.");
    database.addTags("External System");

    gameOfAdvisors.uses(oauth2Provider, "Authentifiziert Benutzer über OAuth2");
    gameOfAdvisors.uses(database, "Liest und schreibt Daten");

    // Define containers (high-level components)
    Container webApplication =
        gameOfAdvisors.addContainer(
            "Web Application",
            "Stellt die Benutzeroberfläche bereit und verarbeitet HTTP-Anfragen.",
            "Spring Boot / Spring MVC");

    Container domainLayer =
        gameOfAdvisors.addContainer(
            "Domain Layer",
            "Enthält die Kerngeschäftslogik und Domain-Entitäten (Student, Professor, Administrator).",
            "Java");

    Container applicationLayer =
        gameOfAdvisors.addContainer(
            "Application Layer",
            "Enthält die Use Cases und Application Services (StudentApplicationService, ProfessorApplicationService).",
            "Spring");

    Container adapterLayer =
        gameOfAdvisors.addContainer(
            "Adapter Layer",
            "Enthält Input-Adapter (Web Controllers) und Output-Adapter (Repository Implementations).",
            "Spring MVC / Spring Data JDBC");

    // Define relationships between containers
    student.uses(webApplication, "Nutzt die Web-Oberfläche", "HTTPS");
    professor.uses(webApplication, "Nutzt die Web-Oberfläche", "HTTPS");
    admin.uses(webApplication, "Nutzt die Web-Oberfläche", "HTTPS");

    webApplication.uses(adapterLayer, "Delegiert Anfragen an Controller");
    adapterLayer.uses(applicationLayer, "Ruft Application Services auf");
    applicationLayer.uses(domainLayer, "Verwendet Domain-Entitäten und Geschäftslogik");
    adapterLayer.uses(database, "Liest und schreibt Daten", "JDBC");
    webApplication.uses(oauth2Provider, "Authentifiziert", "HTTPS/OAuth2");

    // Create views
    ViewSet views = workspace.getViews();

    // System Context view
    SystemContextView contextView =
        views.createSystemContextView(
            gameOfAdvisors,
            "SystemContext",
            "Der System-Kontext für Game of Advisors zeigt die Benutzer und externen Systeme.");
    contextView.addAllSoftwareSystems();
    contextView.addAllPeople();

    // Container view
    ContainerView containerView =
        views.createContainerView(
            gameOfAdvisors,
            "Containers",
            "Die Container-Ansicht zeigt die Onion-Architektur mit ihren Schichten.");
    containerView.addAllContainers();
    containerView.addAllPeople();
    containerView.add(oauth2Provider);
    containerView.add(database);

    return workspace;
  }
}
