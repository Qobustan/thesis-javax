package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor;

import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor.resources.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.data.annotation.Id;

/**
 * Domain model for Professor (Betreuer/Advisor) aggregate root.
 *
 * <p>A Professor has a profile with contact information, subject area expertise, and can publish
 * thesis topics with associated files and links.
 */
@Deprecated(forRemoval = true)
public class Professor implements ProfessorView {

  private static final Logger LOGGER = Logger.getLogger(Professor.class.getName());

  @Id private final Long id;

  @NotBlank(message = "Vorname ist erforderlich")
  private final String firstName;

  @NotBlank(message = "Name ist erforderlich")
  private final String name;

  private final Email email;

  private final Set<SubjectTag> subjectTags; // Fachgebiete
  private final Set<InformationFile> profileFiles;
  private final Set<WebLink> profileLinks;
  private final Set<Topic> topics;

  /** Constructor for creating a new Professor without persistence ID. */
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

  /** Full constructor with ID for persistence. */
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
    return email;
  }

  public Set<SubjectTag> getSubjectTags() {
    return Collections.unmodifiableSet(subjectTags);
  }

  public Set<InformationFile> getProfileFiles() {
    return Collections.unmodifiableSet(profileFiles);
  }

  public Set<WebLink> getProfileLinks() {
    return Collections.unmodifiableSet(profileLinks);
  }

  public Set<Topic> getTopics() {
    return Collections.unmodifiableSet(topics);
  }

  /**
   * Finds topics that match the student's interests and completed courses.
   *
   * @param studentInterests Set of interest tags from student
   * @param completedCourses Set of completed course names
   * @return Set of matching topics
   */
  public Set<Topic> findMatchingTopics(Set<String> studentInterests, Set<String> completedCourses) {
    Set<Topic> matches = new HashSet<>();
    for (Topic topic : topics) {
      // Check if student meets course requirements
      if (!topic.meetsRequirements(completedCourses)) {
        continue;
      }

      // Check if topic tags overlap with student interests
      boolean hasMatchingInterest =
          topic.getSubjectTags().stream().anyMatch(tag -> studentInterests.contains(tag.value()));

      if (hasMatchingInterest || topic.getSubjectTags().isEmpty()) {
        matches.add(topic);
      }
    }
    return Collections.unmodifiableSet(matches);
  }
}
