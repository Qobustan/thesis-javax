package de.hhu.javax.gameofadvistors.domain.model.professor;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMemberObjectInterface;
import jakarta.validation.constraints.NotBlank;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Entity representing a thesis topic (Thema) as part of the Professor aggregate. A topic can have
 * requirements (courses), files, links, and subject tags.
 *
 * <p>Topics are identified by their title within the aggregate. Two topics with the same title are
 * considered equal, regardless of their persistence ID.
 */
@AggregateMember
@AggregateMemberObjectInterface(forArchUnit = true)
public class Topic {

  private final Long id;

  @NotBlank(message = "Topic title is required")
  private final String title;

  private final String description; // Optional, Markdown format

  private final Set<String> requiredCourses; // Veranstaltungen
  private final Set<InformationFile> files;
  private final Set<WebLink> links;
  private final Set<SubjectTag> subjectTags;

  /** Constructor for creating a new topic without persistence ID. */
  public Topic(
      String title,
      String description,
      Set<String> requiredCourses,
      Set<InformationFile> files,
      Set<WebLink> links,
      Set<SubjectTag> subjectTags) {
    this(null, title, description, requiredCourses, files, links, subjectTags);
  }

  /** Full constructor with ID for persistence. */
  public Topic(
      Long id,
      String title,
      String description,
      Set<String> requiredCourses,
      Set<InformationFile> files,
      Set<WebLink> links,
      Set<SubjectTag> subjectTags) {
    Objects.requireNonNull(title, "Title must not be null");
    if (title.isBlank()) {
      throw new IllegalArgumentException("Title must not be blank");
    }

    this.id = id;
    this.title = title;
    this.description = description; // Can be null or empty
    this.requiredCourses = new HashSet<>(requiredCourses != null ? requiredCourses : Set.of());
    this.files = new HashSet<>(files != null ? files : Set.of());
    this.links = new HashSet<>(links != null ? links : Set.of());
    this.subjectTags = new HashSet<>(subjectTags != null ? subjectTags : Set.of());
  }

  public Long getId() {
    return id;
  }

  public String getTitle() {
    return title;
  }

  public String getDescription() {
    return description;
  }

  public Set<String> getRequiredCourses() {
    return Collections.unmodifiableSet(requiredCourses);
  }

  public Set<InformationFile> getFiles() {
    return Collections.unmodifiableSet(files);
  }

  public Set<WebLink> getLinks() {
    return Collections.unmodifiableSet(links);
  }

  public Set<SubjectTag> getSubjectTags() {
    return Collections.unmodifiableSet(subjectTags);
  }

  /** Checks if a student with given completed courses meets the requirements for this topic. */
  public boolean meetsRequirements(Set<String> completedCourses) {
    if (requiredCourses.isEmpty()) {
      return true; // No requirements
    }
    return completedCourses.containsAll(requiredCourses);
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Topic topic = (Topic) o;
    return Objects.equals(title, topic.title);
  }

  @Override
  public int hashCode() {
    return Objects.hash(title);
  }
}
