package de.hhu.javax.gameofadvistors.adapter.out.persistence.professor;

import de.hhu.javax.gameofadvistors.application.ports.out.ProfessorRepository;
import de.hhu.javax.gameofadvistors.domain.model.professor.Professor;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import java.util.ArrayList;
import java.util.Optional;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persistence adapter implementing the ProfessorRepository port. This adapter bridges the domain
 * layer with Spring Data JDBC.
 */
@Repository
@Transactional
@AggregateMember
public class ProfessorRepositoryAdapter implements ProfessorRepository {

  private final ProfessorJdbcRepository jdbcRepository;
  private final JdbcAggregateTemplate jdbcAggregateTemplate;

  public ProfessorRepositoryAdapter(
      ProfessorJdbcRepository jdbcRepository, JdbcAggregateTemplate jdbcAggregateTemplate) {
    this.jdbcRepository = jdbcRepository;
    this.jdbcAggregateTemplate = jdbcAggregateTemplate;
  }

  @Override
  public Professor save(Professor professor) {
    ProfessorEntity entity = ProfessorMapper.toEntity(professor);
    ProfessorEntity savedEntity = jdbcRepository.save(entity);
    return ProfessorMapper.toDomain(savedEntity);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Professor> findById(Long id) {
    return jdbcRepository.findById(id).map(ProfessorMapper::toDomain);
  }

  @Override
  @Transactional(readOnly = true)
  public boolean existsById(Long id) {
    return jdbcRepository.existsById(id);
  }

  @Override
  public void deleteById(Long id) {
    jdbcRepository.deleteById(id);
  }

  @Override
  public Professor insert(Professor professor) {
    ProfessorEntity entity = ProfessorMapper.toEntity(professor);
    ProfessorEntity insertedEntity = jdbcAggregateTemplate.insert(entity);
    return ProfessorMapper.toDomain(insertedEntity);
  }

  @Override
  @Transactional(readOnly = true)
  public Iterable<Professor> findAll() {
    Iterable<ProfessorEntity> entities = jdbcRepository.findAll();
    ArrayList<Professor> professors = new ArrayList<>();
    entities.forEach(entity -> professors.add(ProfessorMapper.toDomain(entity)));
    return professors;
  }
}
