package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/** Spring Data JDBC Repository for Student entities. */
@Repository
@Deprecated(forRemoval = true)
public interface StudentRepository extends CrudRepository<Student, Long> {}
