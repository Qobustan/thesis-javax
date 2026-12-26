package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor;

import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Service for managing Professor entities. */
@Service
@Deprecated(forRemoval = true)
public class ProfessorService {

  private final ProfessorRepository professorRepository;

  @Autowired
  public ProfessorService(ProfessorRepository professorRepository) {
    this.professorRepository = professorRepository;
  }

  @Transactional(readOnly = true)
  public Optional<Professor> loadProfessor(Long id) {
    return professorRepository.findById(id);
  }
}
