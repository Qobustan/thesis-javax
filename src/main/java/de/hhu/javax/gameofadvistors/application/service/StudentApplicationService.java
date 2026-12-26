package de.hhu.javax.gameofadvistors.application.service;

import de.hhu.javax.gameofadvistors.application.ports.out.StudentRepository;
import de.hhu.javax.gameofadvistors.domain.model.student.Student;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Application service for Student use cases in the Onion Architecture. This service orchestrates
 * student-related operations.
 */
@Service
public class StudentApplicationService {

  private final StudentRepository studentRepository;

  public StudentApplicationService(StudentRepository studentRepository) {
    this.studentRepository = studentRepository;
  }

  @Transactional
  public Student createStudent(String firstName, String lastName) {
    Objects.requireNonNull(firstName, "First name must not be null");
    Objects.requireNonNull(lastName, "Last name must not be null");
    Student neu = Student.createFromRegistration(firstName, lastName, new HashSet<>());
    @SuppressWarnings("inline")
    Student saved = studentRepository.save(neu);
    /*
       Hier könnte potenziell noch Konfigurationscode folgen -> daher kein inline
    */
    return saved;
  }

  /**
   * Creates a Student from registration data (firstname, lastname, unikennung, interests). This
   * replaces the old preaggregate approach with direct domain model usage. The student's GitHub user
   * ID is stored as the persistent ID so that role lookups by GitHub ID work correctly.
   *
   * @param githubId The GitHub user ID of the registering user
   * @param firstname Student's first name
   * @param lastname Student's last name
   * @param unikennung Student's university ID
   * @param interessen List of interests as strings
   * @return The saved Student entity
   */
  @Transactional
  public Student createStudentFromRegistration(
      Long githubId,
      String firstname,
      String lastname,
      String unikennung,
      ArrayList<String> interessen) {
    Objects.requireNonNull(githubId, "GitHub ID must not be null!");
    Objects.requireNonNull(firstname, "Firstname must not be null!");
    Objects.requireNonNull(lastname, "Lastname must not be null!");
    Objects.requireNonNull(unikennung, "Unikennung must not be null!");

    // Use factory method from aggregate root to encapsulate value object creation
    Set<String> interestStrings = interessen != null ? new HashSet<>(interessen) : new HashSet<>();
    Student neu = Student.createFromRegistrationWithId(githubId, firstname, lastname, interestStrings);

    @SuppressWarnings("inline")
    Student saved = studentRepository.insert(neu);
    /*
       Hier könnte potenziell noch Konfigurationscode folgen -> daher kein inline
    */
    return saved;
  }

  @Transactional(readOnly = true)
  public Optional<Student> loadStudent(Long id) {
    return studentRepository.findById(id);
  }

  /**
   * Adds an interest to a student's profile.
   *
   * @param studentId the student's ID
   * @param interest the interest string
   * @throws IllegalArgumentException if the student is not found
   */
  @Transactional
  public Student addInterest(Long studentId, String interest) {
    Student student =
        studentRepository
            .findById(studentId)
            .orElseThrow(
                () -> new IllegalArgumentException("Student nicht gefunden: " + studentId));
    return studentRepository.save(student.withAddedInterest(interest));
  }

  /**
   * Removes an interest from a student's profile.
   *
   * @param studentId the student's ID
   * @param interest the interest string to remove
   * @throws IllegalArgumentException if the student is not found
   */
  @Transactional
  public Student removeInterest(Long studentId, String interest) {
    Student student =
        studentRepository
            .findById(studentId)
            .orElseThrow(
                () -> new IllegalArgumentException("Student nicht gefunden: " + studentId));
    return studentRepository.save(student.withRemovedInterest(interest));
  }

  /**
   * Adds a completed course to a student's profile.
   *
   * @param studentId the student's ID
   * @param courseName the course name
   * @throws IllegalArgumentException if the student is not found
   */
  @Transactional
  public Student addCompletedCourse(Long studentId, String courseName) {
    Student student =
        studentRepository
            .findById(studentId)
            .orElseThrow(
                () -> new IllegalArgumentException("Student nicht gefunden: " + studentId));
    return studentRepository.save(student.withAddedCompletedCourse(courseName));
  }

  /**
   * Removes a completed course from a student's profile.
   *
   * @param studentId the student's ID
   * @param courseName the course name to remove
   * @throws IllegalArgumentException if the student is not found
   */
  @Transactional
  public Student removeCompletedCourse(Long studentId, String courseName) {
    Student student =
        studentRepository
            .findById(studentId)
            .orElseThrow(
                () -> new IllegalArgumentException("Student nicht gefunden: " + studentId));
    return studentRepository.save(student.withRemovedCompletedCourse(courseName));
  }
}
