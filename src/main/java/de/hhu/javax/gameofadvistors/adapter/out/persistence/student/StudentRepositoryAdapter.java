package de.hhu.javax.gameofadvistors.adapter.out.persistence.student;

import de.hhu.javax.gameofadvistors.application.ports.out.StudentRepository;
import de.hhu.javax.gameofadvistors.domain.model.student.Student;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import java.util.Optional;
import org.springframework.data.jdbc.core.JdbcAggregateTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persistence adapter implementing the StudentRepository port. This adapter bridges the domain
 * layer with Spring Data JDBC.
 */
@Repository
@Transactional
@AggregateMember
public class StudentRepositoryAdapter implements StudentRepository {

  private final StudentJdbcRepository jdbcRepository;
  private final JdbcAggregateTemplate jdbcAggregateTemplate;

  public StudentRepositoryAdapter(
      StudentJdbcRepository jdbcRepository, JdbcAggregateTemplate jdbcAggregateTemplate) {
    this.jdbcRepository = jdbcRepository;
    this.jdbcAggregateTemplate = jdbcAggregateTemplate;
  }

  @Override
  public Student save(Student student) {
    StudentEntity entity = StudentMapper.toEntity(student);
    StudentEntity savedEntity = jdbcRepository.save(entity);
    return StudentMapper.toDomain(savedEntity);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Student> findById(Long id) {
    return jdbcRepository.findById(id).map(StudentMapper::toDomain);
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
  public Student insert(Student student) {
    StudentEntity entity = StudentMapper.toEntity(student);
    StudentEntity insertedEntity = jdbcAggregateTemplate.insert(entity);
    return StudentMapper.toDomain(insertedEntity);
  }
}
