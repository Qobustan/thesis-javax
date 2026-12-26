package de.hhu.javax.gameofadvistors.adapter.out.persistence.student;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

/**
 * Spring Data JDBC Entity for Student persistence. This is part of the persistence adapter in the
 * Onion Architecture. Uses only primitives and simple types - no domain value objects.
 */
@Table("student")
public class StudentEntity {

  @Id private final Long id;

  private final String firstName;
  private final String lastName;

  // Using array columns instead of junction tables (V3 migration)
  @Column("completed_courses_array")
  private final Set<String> completedCourses;

  @Column("interests_array")
  private final Set<String> interests;

  @PersistenceCreator
  public StudentEntity(
      Long id,
      String firstName,
      String lastName,
      Set<String> completedCourses,
      Set<String> interests) {
    this.id = id;
    this.firstName = firstName;
    this.lastName = lastName;
    this.completedCourses = completedCourses != null ? completedCourses : new HashSet<>();
    this.interests = interests != null ? interests : new HashSet<>();
  }

  public StudentEntity(Long id, String firstName, String lastName) {
    Objects.requireNonNull(firstName, "Student first name may not be null!");
    Objects.requireNonNull(lastName, "Student last name may not be null!");
    this.id = id;
    this.firstName = firstName;
    this.lastName = lastName;
    this.completedCourses = new HashSet<>();
    this.interests = new HashSet<>();
  }

  public StudentEntity(String firstName, String lastName) {
    Objects.requireNonNull(firstName, "Student first name may not be null!");
    Objects.requireNonNull(lastName, "Student last name may not be null!");
    this.id = null;
    this.firstName = firstName;
    this.lastName = lastName;
    this.completedCourses = new HashSet<>();
    this.interests = new HashSet<>();
  }

  public Long getId() {
    return id;
  }

  public String getFirstName() {
    return firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public Set<String> getCompletedCourses() {
    return completedCourses;
  }

  public Set<String> getInterests() {
    return interests;
  }
}
