package de.hhu.javax.gameofadvistors.domain.model.professor;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateRoot;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Pure domain entity without Spring annotations. Represents a Professor (Betreuer/Advisor) in the
 * domain model.
 *
 * <p>A Professor has a profile with contact information, subject area expertise, and can publish
 * thesis topics with associated files and links.
 */
@AggregateRoot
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

  /**
   * Factory method for creating a Professor from registration data. Encapsulates the creation of
   * all value objects within the aggregate root.
   *
   * @param githubId The GitHub user ID to use as the professor's persistent ID
   * @param firstName Professor's first name
   * @param lastName Professor's last name
   * @param emailAddress Email address string (may be null or blank)
   * @param subjectTagValues Set of subject tag strings
   * @param topicTitles List of topic title strings
   * @return A new Professor instance ready for insertion
   */
  @NotNull
  public static Professor createFromRegistration(
      Long githubId,
      String firstName,
      String lastName,
      String emailAddress,
      java.util.List<String> subjectTagValues,
      java.util.List<String> topicTitles) {
    Objects.requireNonNull(githubId, "GitHub ID must not be null");
    Objects.requireNonNull(firstName, "Vorname must not be null");
    Objects.requireNonNull(lastName, "Name must not be null");

    Email email = null;
    if (emailAddress != null && !emailAddress.isBlank()) {
      try {
        email = new Email(emailAddress.trim());
      } catch (IllegalArgumentException ignored) {
        // invalid email format – stored as null
      }
    }

    Set<SubjectTag> tags = new HashSet<>();
    if (subjectTagValues != null) {
      for (String v : subjectTagValues) {
        if (v != null && !v.isBlank()) {
          tags.add(new SubjectTag(v.trim()));
        }
      }
    }

    Set<Topic> topics = new HashSet<>();
    if (topicTitles != null) {
      for (String t : topicTitles) {
        if (t != null && !t.isBlank()) {
          topics.add(new Topic(t.trim(), null, Set.of(), Set.of(), Set.of(), Set.of()));
        }
      }
    }

    return new Professor(githubId, firstName, lastName, email, tags, Set.of(), Set.of(), topics);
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

  /**
   * Factory method for reconstructing a Professor from persistence with an ID. This method is
   * intended for use by persistence mappers only.
   *
   * @param id The persistence ID
   * @param firstName Professor's first name
   * @param name Professor's last name
   * @param email Email (can be null)
   * @param subjectTags Set of subject tags
   * @param profileFiles Set of profile files
   * @param profileLinks Set of profile links
   * @param topics Set of topics
   * @return A reconstructed Professor instance
   */
  @NotNull
  public static Professor reconstructFromPersistence(
      Long id,
      String firstName,
      String name,
      Email email,
      Set<SubjectTag> subjectTags,
      Set<InformationFile> profileFiles,
      Set<WebLink> profileLinks,
      Set<Topic> topics) {
    return new Professor(
        id, firstName, name, email, subjectTags, profileFiles, profileLinks, topics);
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

  /**
   * Returns the string values of all subject tags. Allows non-aggregate classes to access tag
   * values without directly depending on the SubjectTag aggregate member.
   */
  public Set<String> getSubjectTagValues() {
    Set<String> values = new HashSet<>();
    for (SubjectTag tag : subjectTags) {
      values.add(tag.value());
    }
    return Collections.unmodifiableSet(values);
  }

  /**
   * Returns the titles of all topics. Allows non-aggregate classes to access topic titles without
   * directly depending on the Topic aggregate member.
   */
  public List<String> getTopicTitles() {
    List<String> titles = new ArrayList<>();
    for (Topic topic : topics) {
      titles.add(topic.getTitle());
    }
    titles.sort(Comparator.naturalOrder());
    return Collections.unmodifiableList(titles);
  }

  /**
   * Returns the email address as a plain String, or null if no email is set. Allows non-aggregate
   * classes to access the email value without directly depending on the Email aggregate member.
   */
  public String getEmailAddress() {
    return email != null ? email.address() : null;
  }

  /**
   * Returns a new Professor with the given subject tag added.
   *
   * @param tagValue the subject tag value to add
   * @return a new Professor instance with the tag added
   */
  @NotNull
  public Professor withAddedSubjectTag(String tagValue) {
    Set<SubjectTag> updatedTags = new HashSet<>(subjectTags);
    updatedTags.add(new SubjectTag(tagValue));
    return new Professor(
        id, firstName, name, email, updatedTags, profileFiles, profileLinks, topics);
  }

  /**
   * Returns a new Professor with the given subject tag removed.
   *
   * @param tagValue the subject tag value to remove
   * @return a new Professor instance with the tag removed
   */
  @NotNull
  public Professor withRemovedSubjectTag(String tagValue) {
    Set<SubjectTag> updatedTags = new HashSet<>(subjectTags);
    updatedTags.removeIf(tag -> tag.value().equals(tagValue));
    return new Professor(
        id, firstName, name, email, updatedTags, profileFiles, profileLinks, topics);
  }

  /**
   * Returns a new Professor with the given topic title added.
   *
   * @param topicTitle the topic title to add
   * @return a new Professor instance with the topic added
   */
  @NotNull
  public Professor withAddedTopic(String topicTitle) {
    Set<Topic> updatedTopics = new HashSet<>(topics);
    updatedTopics.add(new Topic(topicTitle, null, Set.of(), Set.of(), Set.of(), Set.of()));
    return new Professor(
        id, firstName, name, email, subjectTags, profileFiles, profileLinks, updatedTopics);
  }

  /**
   * Returns a new Professor with the given topic removed (matched by title).
   *
   * @param topicTitle the topic title to remove
   * @return a new Professor instance with the topic removed
   */
  @NotNull
  public Professor withRemovedTopic(String topicTitle) {
    Set<Topic> updatedTopics = new HashSet<>(topics);
    updatedTopics.removeIf(topic -> topic.getTitle().equals(topicTitle));
    return new Professor(
        id, firstName, name, email, subjectTags, profileFiles, profileLinks, updatedTopics);
  }

  /**
   * Returns a new Professor with the given web link added to the profile.
   *
   * @param url the URL of the link
   * @param displayText the display text of the link
   * @return a new Professor instance with the link added
   */
  @NotNull
  public Professor withAddedProfileLink(String url, String displayText) {
    Set<WebLink> updatedLinks = new HashSet<>(profileLinks);
    updatedLinks.add(new WebLink(url, displayText));
    return new Professor(
        id, firstName, name, email, subjectTags, profileFiles, updatedLinks, topics);
  }

  /**
   * Returns a new Professor with the given web link removed (matched by URL).
   *
   * @param url the URL of the link to remove
   * @return a new Professor instance with the link removed
   */
  @NotNull
  public Professor withRemovedProfileLink(String url) {
    Set<WebLink> updatedLinks = new HashSet<>(profileLinks);
    updatedLinks.removeIf(link -> link.url().equals(url));
    return new Professor(
        id, firstName, name, email, subjectTags, profileFiles, updatedLinks, topics);
  }

  /**
   * Returns a new Professor with the given information file added to the profile.
   *
   * @param file the file to add
   * @return a new Professor instance with the file added
   */
  @NotNull
  public Professor withAddedProfileFile(InformationFile file) {
    Set<InformationFile> updatedFiles = new HashSet<>(profileFiles);
    updatedFiles.add(file);
    return new Professor(
        id, firstName, name, email, subjectTags, updatedFiles, profileLinks, topics);
  }

  /**
   * Returns a new Professor with a new information file added, created from the given parameters.
   *
   * @param title the file title
   * @param description the optional description
   * @param fileName the stored file name
   * @param uploader the uploader's login
   * @param uploadDate the upload timestamp
   * @param fileTypeStr the file type string (pdf, zip, markdown)
   * @return a new Professor instance with the file added
   */
  @NotNull
  public Professor withAddedProfileFileFromParams(
      String title,
      String description,
      String fileName,
      String uploader,
      LocalDateTime uploadDate,
      String fileTypeStr) {
    InformationFile.FileType fileType = InformationFile.FileType.valueOf(fileTypeStr.toUpperCase());
    InformationFile file =
        new InformationFile(title, description, fileName, uploader, uploadDate, fileType);
    return withAddedProfileFile(file);
  }
}
