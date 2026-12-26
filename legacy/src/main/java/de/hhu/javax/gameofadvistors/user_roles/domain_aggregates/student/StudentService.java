package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student;

import de.hhu.javax.gameofadvistors.application.service.StudentApplicationService;
import de.hhu.javax.gameofadvistors.authentification.register.PreaggregateStudent;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources.Name;
import java.util.Objects;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service for managing Student entities. */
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
  @Autowired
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

  /**
   * Creates a Student from preaggregate data. This method integrates the preaggregate logic
   * directly into the aggregate via factory method.
   *
   * @param preaggregateStudent The preaggregate data object
   * @return The saved Student entity
   * @deprecated Use Student.fromPreaggregateData() factory method directly instead
   */
  @Deprecated(forRemoval = true)
  @Transactional
  public Student createStudentWithPreaggregateData(PreaggregateStudent preaggregateStudent) {
    Objects.requireNonNull(preaggregateStudent, "Preaggregate student must not be null!");

    // Use the Student aggregate's factory method that integrates preaggregate logic
    Student neu =
        Student.fromPreaggregateData(
            preaggregateStudent.getFirstname(),
            preaggregateStudent.getLastname(),
            preaggregateStudent.getUnikennung(),
            preaggregateStudent.getInteressen());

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
