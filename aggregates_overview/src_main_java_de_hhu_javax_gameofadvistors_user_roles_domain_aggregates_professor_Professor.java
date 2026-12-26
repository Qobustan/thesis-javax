package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Domain model for Professor (Betreuer/Advisor) aggregate root.
 *
 * <p>A Professor has a profile with contact information, subject area expertise, and can publish
 * thesis topics with associated files and links.
 */
public class Professor implements ProfessorView {

  private static final Logger LOGGER = Logger.getLogger(Professor.class.getName());

  private final Long id;

  @NotBlank(message = "Vorname ist erforderlich")
  private final String firstName;

  @NotBlank(message = "Name ist erforderlich")
  private final String name;

  private final Email email;

  private final Set<SubjectTag> subjectTags; // Fachgebiete
  private final Set<InformationFile> profileFiles;
  private final Set<WebLink> profileLinks;
  private final Set<Topic> topics;

  /**
   * Constructor for creating a new Professor without persistence ID.
   */
  private Professor(
      String firstName,
      String name,
      Email email,
      Set<SubjectTag> subjectTags,
      Set<InformationFile> profileFiles,
      Set<WebLink> profileLinks,
      Set<Topic> topics) {
    this(null, firstName, name, email, subjectTags, profileFiles, profileLinks, topics);
  }

  /**
   * Full constructor with ID for persistence.
   */
  private Professor(
      Long id,
      String firstName,
      String name,
      Email email,
      Set<SubjectTag> subjectTags,
      Set<InformationFile> profileFiles,
      Set<WebLink> profileLinks,
      Set<Topic> topics) {
    this.id = id;
    this.firstName = Objects.requireNonNull(firstName, "Vorname darf nicht null sein");
    this.name = Objects.requireNonNull(name, "Name darf nicht null sein");
    this.email = email; // Can be null initially
    this.subjectTags = new HashSet<>(subjectTags != null ? subjectTags : Set.of());
    this.profileFiles = new HashSet<>(profileFiles != null ? profileFiles : Set.of());
    this.profileLinks = new HashSet<>(profileLinks != null ? profileLinks : Set.of());
    this.topics = new HashSet<>(topics != null ? topics : Set.of());
    LOGGER.log(Level.INFO, "Eine neue Professoreninstanz wurde erstellt!");
  }

  @NotNull
  public static Professor createNewProfessor(String firstName, String name) {
    return new Professor(firstName, name, null, Set.of(), Set.of(), Set.of(), Set.of());
  }

  @NotNull
  public static Professor createNewProfessor(String firstName, String name, Email email) {
    return new Professor(firstName, name, email, Set.of(), Set.of(), Set.of(), Set.of());
  }

  @NotNull
  public static Professor createProfessorWithDetails(
      String firstName,
      String name,
      Email email,
      Set<SubjectTag> subjectTags,
      Set<InformationFile> profileFiles,
      Set<WebLink> profileLinks,
      Set<Topic> topics) {
    return new Professor(firstName, name, email, subjectTags, profileFiles, profileLinks, topics);
  }

  public Long getId() {
    return id;
  }

  public String getFirstName() {
    return firstName;
  }

  public String getName() {
    return name;
  }

  public Email getEmail() {
