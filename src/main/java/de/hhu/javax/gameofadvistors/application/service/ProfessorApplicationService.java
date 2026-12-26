package de.hhu.javax.gameofadvistors.application.service;

import de.hhu.javax.gameofadvistors.application.ports.out.ProfessorRepository;
import de.hhu.javax.gameofadvistors.domain.model.professor.Professor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for Professor use cases in the Onion Architecture. This service orchestrates
 * professor-related operations.
 */
@Service
public class ProfessorApplicationService {

  private final ProfessorRepository professorRepository;
  private final StudentApplicationService studentApplicationService;

  public ProfessorApplicationService(
      ProfessorRepository professorRepository,
      StudentApplicationService studentApplicationService) {
    this.professorRepository = professorRepository;
    this.studentApplicationService = studentApplicationService;
  }

  @Transactional(readOnly = true)
  public Optional<Professor> loadProfessor(Long id) {
    return professorRepository.findById(id);
  }

  @Transactional(readOnly = true)
  public Iterable<Professor> findAllProfessors() {
    return professorRepository.findAll();
  }

  /**
   * Creates a Professor from registration data. The professor's GitHub user ID is used as the
   * persistent ID.
   *
   * @param githubId The GitHub user ID of the registering professor
   * @param firstName Professor's first name
   * @param lastName Professor's last name
   * @param emailAddress Professor's email (may be null or blank)
   * @param subjectTags List of subject tag values
   * @param topicTitles List of thesis topic titles
   * @return The saved Professor entity
   */
  @Transactional
  public Professor createProfessorFromRegistration(
      Long githubId,
      String firstName,
      String lastName,
      String emailAddress,
      java.util.List<String> subjectTags,
      java.util.List<String> topicTitles) {
    Objects.requireNonNull(githubId, "GitHub ID must not be null!");
    Objects.requireNonNull(firstName, "Firstname must not be null!");
    Objects.requireNonNull(lastName, "Lastname must not be null!");

    Professor professor =
        Professor.createFromRegistration(
            githubId, firstName, lastName, emailAddress, subjectTags, topicTitles);
    return professorRepository.insert(professor);
  }

  /**
   * Assigns the professor role to the person with the given ID. The person is first looked up in
   * the student table. A new professor entry is then inserted into the database with the same ID,
   * making the person accessible as a professor via the aggregate and persistently stored in the
   * DB.
   *
   * @param betreuerGithubId The GitHub user ID of the person to promote to professor
   * @return The newly created Professor aggregate
   * @throws IllegalArgumentException if no person with that ID exists in the DB, or if the person
   *     already has the professor role
   */
  @Transactional
  public Professor assignProfessorRole(Long betreuerGithubId) {
    if (professorRepository.existsById(betreuerGithubId)) {
      throw new IllegalArgumentException(
          String.format("Person hat bereits die Betreuerrolle: %d", betreuerGithubId));
    }

    var student =
        studentApplicationService
            .loadStudent(betreuerGithubId)
            .orElseThrow(
                () ->
                    new IllegalArgumentException(
                        String.format("Person nicht gefunden: %d", betreuerGithubId)));

    Professor professor =
        Professor.reconstructFromPersistence(
            betreuerGithubId,
            student.getVorname(),
            student.getNachname(),
            null,
            Set.of(),
            Set.of(),
            Set.of(),
            Set.of());

    return professorRepository.insert(professor);
  }

  /**
   * Removes the professor role from the person with the given ID.
   *
   * @param betreuerGithubId The GitHub user ID of the person whose professor role should be removed
   * @throws IllegalArgumentException if no person with that ID has the professor role
   */
  @Transactional
  public void removeProfessorRole(Long betreuerGithubId) {
    if (!professorRepository.existsById(betreuerGithubId)) {
      throw new IllegalArgumentException(
          String.format("Person hat keine Betreuerrolle: %d", betreuerGithubId));
    }
    professorRepository.deleteById(betreuerGithubId);
  }

  /**
   * Adds a subject tag (Fachgebiet) to a professor's profile.
   *
   * @param professorId the professor's ID
   * @param tagValue the subject tag value
   * @throws IllegalArgumentException if the professor is not found
   */
  @Transactional
  public Professor addSubjectTag(Long professorId, String tagValue) {
    Professor professor =
        professorRepository
            .findById(professorId)
            .orElseThrow(
                () -> new IllegalArgumentException("Professor nicht gefunden: " + professorId));
    return professorRepository.save(professor.withAddedSubjectTag(tagValue));
  }

  /**
   * Removes a subject tag (Fachgebiet) from a professor's profile.
   *
   * @param professorId the professor's ID
   * @param tagValue the subject tag value to remove
   * @throws IllegalArgumentException if the professor is not found
   */
  @Transactional
  public Professor removeSubjectTag(Long professorId, String tagValue) {
    Professor professor =
        professorRepository
            .findById(professorId)
            .orElseThrow(
                () -> new IllegalArgumentException("Professor nicht gefunden: " + professorId));
    return professorRepository.save(professor.withRemovedSubjectTag(tagValue));
  }

  /**
   * Adds a thesis topic to a professor's profile.
   *
   * @param professorId the professor's ID
   * @param topicTitle the topic title
   * @throws IllegalArgumentException if the professor is not found
   */
  @Transactional
  public Professor addTopic(Long professorId, String topicTitle) {
    Professor professor =
        professorRepository
            .findById(professorId)
            .orElseThrow(
                () -> new IllegalArgumentException("Professor nicht gefunden: " + professorId));
    return professorRepository.save(professor.withAddedTopic(topicTitle));
  }

  /**
   * Removes a thesis topic from a professor's profile by title.
   *
   * @param professorId the professor's ID
   * @param topicTitle the topic title to remove
   * @throws IllegalArgumentException if the professor is not found
   */
  @Transactional
  public Professor removeTopic(Long professorId, String topicTitle) {
    Professor professor =
        professorRepository
            .findById(professorId)
            .orElseThrow(
                () -> new IllegalArgumentException("Professor nicht gefunden: " + professorId));
    return professorRepository.save(professor.withRemovedTopic(topicTitle));
  }

  /**
   * Adds a web link to a professor's profile.
   *
   * @param professorId the professor's ID
   * @param url the URL
   * @param displayText the display text for the link
   * @throws IllegalArgumentException if the professor is not found
   */
  @Transactional
  public Professor addProfileLink(Long professorId, String url, String displayText) {
    Professor professor =
        professorRepository
            .findById(professorId)
            .orElseThrow(
                () -> new IllegalArgumentException("Professor nicht gefunden: " + professorId));
    return professorRepository.save(professor.withAddedProfileLink(url, displayText));
  }

  /**
   * Removes a web link from a professor's profile by URL.
   *
   * @param professorId the professor's ID
   * @param url the URL of the link to remove
   * @throws IllegalArgumentException if the professor is not found
   */
  @Transactional
  public Professor removeProfileLink(Long professorId, String url) {
    Professor professor =
        professorRepository
            .findById(professorId)
            .orElseThrow(
                () -> new IllegalArgumentException("Professor nicht gefunden: " + professorId));
    return professorRepository.save(professor.withRemovedProfileLink(url));
  }

  /**
   * Adds an information file to a professor's profile.
   *
   * @param professorId the professor's ID
   * @param title the file title
   * @param description the optional file description
   * @param fileName the stored file name
   * @param uploader the uploader's login name
   * @param fileTypeStr the file type string (PDF, ZIP, MARKDOWN)
   * @throws IllegalArgumentException if the professor is not found
   */
  @Transactional
  public Professor addProfileFile(
      Long professorId,
      String title,
      String description,
      String fileName,
      String uploader,
      String fileTypeStr) {
    Professor professor =
        professorRepository
            .findById(professorId)
            .orElseThrow(
                () -> new IllegalArgumentException("Professor nicht gefunden: " + professorId));
    return professorRepository.save(
        professor.withAddedProfileFileFromParams(
            title, description, fileName, uploader, LocalDateTime.now(), fileTypeStr));
  }

  /**
   * Finds professors that match the given student interests and completed courses. For each
   * professor, finds matching topics. Returns professors that either have matching topics or whose
   * subject tags match the student's interests.
   *
   * @param studentInterests set of interest strings from the student
   * @param completedCourses set of completed course names from the student
   * @return list of professors with at least one matching topic or matching subject tag
   */
  @Transactional(readOnly = true)
  public List<Professor> findMatchingProfessors(
      Set<String> studentInterests, Set<String> completedCourses) {
    Iterable<Professor> allProfessors = professorRepository.findAll();
    List<Professor> matches = new ArrayList<>();
    for (Professor professor : allProfessors) {
      boolean hasMatchingTopics =
          !professor.findMatchingTopics(studentInterests, completedCourses).isEmpty();
      boolean hasMatchingTags =
          professor.getSubjectTagValues().stream().anyMatch(studentInterests::contains);

      if (hasMatchingTopics || hasMatchingTags) {
        matches.add(professor);
      }
    }
    return Collections.unmodifiableList(matches);
  }
}
