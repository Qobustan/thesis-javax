package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JDBC Repository for Student entities.
 *
 * @deprecated This interface is part of the old architecture. For new code, use: - Repository port:
 *     de.hhu.javax.gameofadvistors.application.ports.out.StudentRepository (future) - Repository
 *     impl: de.hhu.javax.gameofadvistors.adapter.out.persistence.StudentRepositoryImpl (future)
 */
@Deprecated
@Repository
public interface StudentRepository extends CrudRepository<Student, Long> {}
