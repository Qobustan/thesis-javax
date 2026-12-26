package de.hhu.javax.gameofadvistors.adapter.out.persistence.student;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

/** Spring Data JDBC Repository interface for StudentEntity. */
@Repository
public interface StudentJdbcRepository extends CrudRepository<StudentEntity, Long> {}
