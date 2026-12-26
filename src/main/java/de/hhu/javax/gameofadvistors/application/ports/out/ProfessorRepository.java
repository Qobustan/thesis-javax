package de.hhu.javax.gameofadvistors.application.ports.out;

import de.hhu.javax.gameofadvistors.domain.model.professor.Professor;
import java.util.Optional;

/**
 * Output port for Professor persistence in Onion Architecture. This port is implemented by the
 * persistence adapter.
 */
public interface ProfessorRepository {

  /**
   * Saves a professor entity.
   *
   * @param professor The professor to save
   * @return The saved professor with ID assigned
   */
  Professor save(Professor professor);

  /**
   * Finds a professor by ID.
   *
   * @param id The professor ID
   * @return Optional containing the professor if found
   */
  Optional<Professor> findById(Long id);

  /**
   * Checks if a professor exists by ID.
   *
   * @param id The professor ID
   * @return true if professor exists
   */
  boolean existsById(Long id);

  /**
   * Deletes a professor by ID.
   *
   * @param id The professor ID
   */
  void deleteById(Long id);

  /**
   * Inserts a professor entity with an explicit ID. Use this when the professor's ID must be set to
   * a specific value (e.g. the GitHub user ID).
   *
   * @param professor The professor to insert
   * @return The inserted professor
   */
  Professor insert(Professor professor);

  /**
   * Returns all professors.
   *
   * @return Iterable of all professors
   */
  Iterable<Professor> findAll();
}
