package de.hhu.javax.gameofadvistors.adapter.out.persistence.professor;

import de.hhu.javax.gameofadvistors.domain.model.professor.Email;
import de.hhu.javax.gameofadvistors.domain.model.professor.InformationFile;
import de.hhu.javax.gameofadvistors.domain.model.professor.Professor;
import de.hhu.javax.gameofadvistors.domain.model.professor.SubjectTag;
import de.hhu.javax.gameofadvistors.domain.model.professor.Topic;
import de.hhu.javax.gameofadvistors.domain.model.professor.WebLink;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Type-safe mapper between domain Professor and persistence ProfessorEntity. This mapper avoids
 * reflection and uses direct access to domain objects.
 */
@AggregateMember
class ProfessorMapper {

  /**
   * Converts domain Professor to persistence ProfessorEntity.
   *
   * @param professor The domain professor
   * @return The persistence entity
   */
  public static ProfessorEntity toEntity(Professor professor) {
    String emailAddress = professor.getEmail() != null ? professor.getEmail().address() : null;

    Set<String> subjectTagStrings =
        professor.getSubjectTags().stream().map(SubjectTag::value).collect(Collectors.toSet());

    Set<ProfessorEntity.PersistenceInformationFile> persistenceFiles =
        professor.getProfileFiles().stream()
            .map(ProfessorMapper::toPersistenceFile)
            .collect(Collectors.toSet());

    Set<ProfessorEntity.PersistenceWebLink> persistenceLinks =
        professor.getProfileLinks().stream()
            .map(ProfessorMapper::toPersistenceLink)
            .collect(Collectors.toSet());

    Set<ProfessorEntity.PersistenceTopic> persistenceTopics =
        professor.getTopics().stream()
            .map(ProfessorMapper::toPersistenceTopic)
            .collect(Collectors.toSet());

    return new ProfessorEntity(
        professor.getId(),
        professor.getFirstName(),
        professor.getName(),
        emailAddress,
        subjectTagStrings,
        persistenceFiles,
        persistenceLinks,
        persistenceTopics);
  }

  /**
   * Converts persistence ProfessorEntity to domain Professor. Uses Professor's factory method for
   * reconstruction.
   *
   * @param entity The persistence entity
   * @return The domain professor
   */
  public static Professor toDomain(ProfessorEntity entity) {
    Email email = entity.getEmailAddress() != null ? new Email(entity.getEmailAddress()) : null;

    Set<SubjectTag> subjectTags =
        entity.getSubjectTags().stream().map(SubjectTag::new).collect(Collectors.toSet());

    Set<InformationFile> profileFiles =
        entity.getProfileFiles().stream()
            .map(ProfessorMapper::toInformationFile)
            .collect(Collectors.toSet());

    Set<WebLink> profileLinks =
        entity.getProfileLinks().stream()
            .map(ProfessorMapper::toWebLink)
            .collect(Collectors.toSet());

    Set<Topic> topics =
        entity.getTopics().stream().map(ProfessorMapper::toTopic).collect(Collectors.toSet());

    return Professor.reconstructFromPersistence(
        entity.getId(),
        entity.getFirstName(),
        entity.getName(),
        email,
        subjectTags,
        profileFiles,
        profileLinks,
        topics);
  }

  // Helper methods to convert from persistence to domain objects

  private static ProfessorEntity.PersistenceInformationFile toPersistenceFile(
      InformationFile file) {
    return new ProfessorEntity.PersistenceInformationFile(
        file.title(),
        file.description(),
        file.fileName(),
        file.uploader(),
        file.uploadDate(),
        file.fileType().name().toLowerCase());
  }

  private static ProfessorEntity.PersistenceWebLink toPersistenceLink(WebLink link) {
    return new ProfessorEntity.PersistenceWebLink(link.url(), link.displayText());
  }

  private static ProfessorEntity.PersistenceTopicFile toPersistenceTopicFile(
      InformationFile file) {
    return new ProfessorEntity.PersistenceTopicFile(
        file.title(),
        file.description(),
        file.fileName(),
        file.uploader(),
        file.uploadDate(),
        file.fileType().name().toLowerCase());
  }

  private static ProfessorEntity.PersistenceTopicLink toPersistenceTopicLink(WebLink link) {
    return new ProfessorEntity.PersistenceTopicLink(link.url(), link.displayText());
  }

  private static ProfessorEntity.PersistenceTopic toPersistenceTopic(Topic topic) {
    Set<ProfessorEntity.PersistenceTopicFile> persistenceFiles =
        topic.getFiles().stream()
            .map(ProfessorMapper::toPersistenceTopicFile)
            .collect(Collectors.toSet());

    Set<ProfessorEntity.PersistenceTopicLink> persistenceLinks =
        topic.getLinks().stream()
            .map(ProfessorMapper::toPersistenceTopicLink)
            .collect(Collectors.toSet());

    Set<String> tagStrings =
        topic.getSubjectTags().stream().map(SubjectTag::value).collect(Collectors.toSet());

    return new ProfessorEntity.PersistenceTopic(
        topic.getId(),
        topic.getTitle(),
        topic.getDescription(),
        new HashSet<>(topic.getRequiredCourses()),
        persistenceFiles,
        persistenceLinks,
        tagStrings);
  }

  private static InformationFile toInformationFile(
      ProfessorEntity.PersistenceInformationFile file) {
    InformationFile.FileType fileType =
        InformationFile.FileType.valueOf(file.fileType().toUpperCase());

    return new InformationFile(
        file.title(),
        file.description(),
        file.fileName(),
        file.uploader(),
        file.uploadDate(),
        fileType);
  }

  private static WebLink toWebLink(ProfessorEntity.PersistenceWebLink link) {
    return new WebLink(link.url(), link.displayText());
  }

  private static InformationFile toTopicInformationFile(
      ProfessorEntity.PersistenceTopicFile file) {
    InformationFile.FileType fileType =
        InformationFile.FileType.valueOf(file.fileType().toUpperCase());

    return new InformationFile(
        file.title(),
        file.description(),
        file.fileName(),
        file.uploader(),
        file.uploadDate(),
        fileType);
  }

  private static WebLink toTopicWebLink(ProfessorEntity.PersistenceTopicLink link) {
    return new WebLink(link.url(), link.displayText());
  }

  private static Topic toTopic(ProfessorEntity.PersistenceTopic topic) {
    Set<InformationFile> files =
        topic.files().stream()
            .map(ProfessorMapper::toTopicInformationFile)
            .collect(Collectors.toSet());

    Set<WebLink> links =
        topic.links().stream()
            .map(ProfessorMapper::toTopicWebLink)
            .collect(Collectors.toSet());

    Set<SubjectTag> tags =
        topic.subjectTags().stream().map(SubjectTag::new).collect(Collectors.toSet());

    return new Topic(
        topic.id(),
        topic.title(),
        topic.description(),
        topic.requiredCourses(),
        files,
        links,
        tags);
  }
}
