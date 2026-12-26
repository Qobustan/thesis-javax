package de.hhu.javax.gameofadvistors.adapter.out.persistence.professor;

import org.springframework.data.repository.CrudRepository;

/** Spring Data JDBC Repository interface for ProfessorEntity. */
interface ProfessorJdbcRepository extends CrudRepository<ProfessorEntity, Long> {}
