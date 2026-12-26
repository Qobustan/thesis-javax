package de.hhu.javax.gameofadvistors.adapter.out.persistence.professor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.MappedCollection;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Spring Data JDBC Entity for Professor persistence. This is part of the persistence adapter in the
 * Onion Architecture. Uses only primitives and simple types - no domain value objects.
 */
@Table("professor")
public class ProfessorEntity {

  @Id private final Long id;

  private final String firstName;
  private final String name;
  private final String emailAddress;

  // Using array column instead of junction table (V3 migration)
  @Column("subject_tags_array")
  private final Set<String> subjectTags;

  @MappedCollection(idColumn = "professor")
  private final Set<PersistenceInformationFile> profileFiles;

  @MappedCollection(idColumn = "professor")
  private final Set<PersistenceWebLink> profileLinks;

  @MappedCollection(idColumn = "professor")
  private final Set<PersistenceTopic> topics;

  @PersistenceCreator
  public ProfessorEntity(
      Long id,
      String firstName,
      String name,
      String emailAddress,
      Set<String> subjectTags,
      Set<PersistenceInformationFile> profileFiles,
      Set<PersistenceWebLink> profileLinks,
      Set<PersistenceTopic> topics) {
    this.id = id;
    this.firstName = firstName;
    this.name = name;
    this.emailAddress = emailAddress;
    this.subjectTags = subjectTags != null ? subjectTags : new HashSet<>();
    this.profileFiles = profileFiles != null ? profileFiles : new HashSet<>();
    this.profileLinks = profileLinks != null ? profileLinks : new HashSet<>();
    this.topics = topics != null ? topics : new HashSet<>();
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

  public String getEmailAddress() {
    return emailAddress;
  }

  public Set<String> getSubjectTags() {
    return subjectTags;
  }

  public Set<PersistenceInformationFile> getProfileFiles() {
    return profileFiles;
  }

  public Set<PersistenceWebLink> getProfileLinks() {
    return profileLinks;
  }

  public Set<PersistenceTopic> getTopics() {
    return topics;
  }

  // Simple DTO classes for nested structures
  @Table("professor_profile_files")
  public record PersistenceInformationFile(
      String title,
      String description,
      String fileName,
      String uploader,
      LocalDateTime uploadDate,
      String fileType) {}

  @Table("professor_profile_links")
  public record PersistenceWebLink(String url, String displayText) {}

  @Table("professor_topics")
  public record PersistenceTopic(
      @Id Long id,
      String title,
      String description,
      @Column("required_courses_array") Set<String> requiredCourses,
      @MappedCollection(idColumn = "professor_topic") Set<PersistenceTopicFile> files,
      @MappedCollection(idColumn = "professor_topic") Set<PersistenceTopicLink> links,
      @Column("subject_tags_array") Set<String> subjectTags) {}

  @Table("professor_topics_files")
  public record PersistenceTopicFile(
      String title,
      String description,
      String fileName,
      String uploader,
      LocalDateTime uploadDate,
      String fileType) {}

  @Table("professor_topics_links")
  public record PersistenceTopicLink(String url, String displayText) {}
}
