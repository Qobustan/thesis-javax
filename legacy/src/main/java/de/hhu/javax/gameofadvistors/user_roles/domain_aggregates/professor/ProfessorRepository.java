package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.professor;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/** Spring Data JDBC Repository for Professor entities. */
@Repository
@Deprecated(forRemoval = true)
public interface ProfessorRepository extends CrudRepository<Professor, Long> {}
