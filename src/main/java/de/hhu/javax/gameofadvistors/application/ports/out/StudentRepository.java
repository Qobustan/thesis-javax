package de.hhu.javax.gameofadvistors.application.ports.out;

import de.hhu.javax.gameofadvistors.domain.model.student.Student;
import java.util.Optional;

/**
 * Output port for Student persistence in Onion Architecture. This port is implemented by the
 * persistence adapter.
 */
public interface StudentRepository {

  /**
   * Saves a student entity.
   *
   * @param student The student to save
   * @return The saved student with ID assigned
   */
  Student save(Student student);

  /**
   * Finds a student by ID.
   *
   * @param id The student ID
   * @return Optional containing the student if found
   */
  Optional<Student> findById(Long id);

  /**
   * Checks if a student exists by ID.
   *
   * @param id The student ID
   * @return true if student exists
   */
  boolean existsById(Long id);

  /**
   * Deletes a student by ID.
   *
   * @param id The student ID
   */
  void deleteById(Long id);

  /**
   * Inserts a student entity with an explicit ID. Use this when the student's ID must be set to a
   * specific value (e.g. the GitHub user ID).
   *
   * @param student The student to insert
   * @return The inserted student
   */
  Student insert(Student student);
}
