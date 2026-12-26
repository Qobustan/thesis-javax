package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources.CompletedCourse;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources.Name;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources.Tag;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.relational.core.mapping.Embedded;

/**
 * Spring Data JDBC Entity for Student persistence.
 *
 * @deprecated This class is part of the old architecture. For new code, use: - Domain model:
 *     de.hhu.javax.gameofadvistors.domain.model.student.Student - JDBC entity:
 *     de.hhu.javax.gameofadvistors.adapter.out.persistence.StudentEntity (future)
 */
@Deprecated
public class Student {

  @Id private final Long id;

  @Embedded(onEmpty = Embedded.OnEmpty.USE_EMPTY)
  private final Name name;

  private final Set<CompletedCourse> completedCourses;
  private final Set<Tag> interests;

  @PersistenceCreator
  public Student(Long id, Name name, Set<CompletedCourse> completedCourses, Set<Tag> interests) {
    this.id = id;
    this.name = name;
    this.completedCourses = completedCourses;
    this.interests = interests;
  }

  public Student(Long id, Name name) {
    Objects.requireNonNull(name, "Student name may not be null!");
    this.id = id;
    this.name = name;
    this.completedCourses = new HashSet<>();
    this.interests = new HashSet<>();
  }

  public Student(Name name) {
    Objects.requireNonNull(name, "Student name may not be null!");
    this.id = null;
    this.name = name;
    this.completedCourses = new HashSet<>();
    this.interests = new HashSet<>();
  }

  public Long getId() {
    return id;
  }

  public Name getName() {
    return name;
  }

  @ToBeClarified
  @LazyResource
  public String getVorname(Name name) {
    return name.firstName();
  }

  @ToBeClarified
  @LazyResource
  public String getNachname(Name name) {
    return name.lastName();
  }

  public Set<CompletedCourse> getCompletedCourses() {
    return completedCourses;
  }

  public Set<Tag> getInterests() {
    return interests;
  }
}
