package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student;

import de.hhu.javax.gameofadvistors.application.service.StudentApplicationService;
import de.hhu.javax.gameofadvistors.authentification.register.PreaggregateStudent;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources.Name;
import java.util.Objects;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * @deprecated This service is part of the old architecture. For new code, use:
 *     de.hhu.javax.gameofadvistors.application.service.StudentApplicationService This class
 *     maintains backwards compatibility.
 */
@Deprecated
@Service
public class StudentService {

  private final StudentRepository studentRepository;
  private final StudentApplicationService applicationService;

  // Constructor for backwards compatibility with tests
  public StudentService(StudentRepository studentRepository) {
    this.studentRepository = studentRepository;
    this.applicationService = null;
  }

  // Constructor with application service for Spring DI
  public StudentService(
      StudentRepository studentRepository, StudentApplicationService applicationService) {
    this.studentRepository = studentRepository;
    this.applicationService = applicationService;
  }

  @Transactional
  public Student createStudent(Name name) {
    Objects.requireNonNull(name, "Name must not be null");
    Student neu = new Student(name);
    @SuppressWarnings("inline")
    Student saved = studentRepository.save(neu);
    /*
       Hier könnte potenziell noch Konfigurationscode folgen -> daher kein inline
    */
    return saved;
  }

  @Transactional
  public Student createStudentWithPreaggregateData(PreaggregateStudent preaggregateStudent) {
    Objects.requireNonNull(preaggregateStudent, "Preaggregate student must not be null!");
    Name name = new Name(preaggregateStudent.getFirstname(), preaggregateStudent.getLastname());
    Objects.requireNonNull(name, "Name must not be null!");
    Student neu = new Student(name);
    Objects.requireNonNull(neu, "Student must not be null!");
    @SuppressWarnings("inline")
    Student saved = studentRepository.save(neu);
    /*
       Hier könnte potenziell noch Konfigurationscode folgen -> daher kein inline
    */
    return saved;
  }

  @Transactional(readOnly = true)
  public Optional<Student> loadStudent(Long id) {
    return studentRepository.findById(id);
  }
}
