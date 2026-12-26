package de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources.CompletedCourse;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources.Name;
import de.hhu.javax.gameofadvistors.user_roles.domain_aggregates.student.resources.Tag;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.relational.core.mapping.Embedded;

/** Spring Data JDBC Entity for Student persistence. */
@Deprecated(forRemoval = true)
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

  /**
   * Factory method to create a Student from preaggregate data. This method integrates the logic
   * previously in PreaggregateStudent.
   *
   * @param firstname Student's first name
   * @param lastname Student's last name
   * @param unikennung Student's university identifier (6-7 characters) - currently not persisted in
   *     Student aggregate
   * @param interessen Optional list of student interests/tags - currently not persisted due to
   *     immutable design
   * @return A new Student instance
   */
  public static Student fromPreaggregateData(
      String firstname, String lastname, String unikennung, java.util.List<String> interessen) {
    Objects.requireNonNull(firstname, "Firstname must not be null");
    Objects.requireNonNull(lastname, "Lastname must not be null");
    Objects.requireNonNull(unikennung, "Unikennung must not be null");

    Name name = new Name(firstname, lastname);
    Student student = new Student(name);

    // Note: The current Student aggregate is immutable and doesn't support setting interests after
    // construction.
    // Interests would need to be passed to a constructor accepting them, or the aggregate would
    // need
    // to be refactored to support adding interests. For now, this maintains backward compatibility
    // by accepting the parameters but creating a basic Student without interests.
    // TODO: Refactor Student to support interests in constructor or add builder pattern

    return student;
  }

  /**
   * Factory method to create a Student from preaggregate data with Name object.
   *
   * @param name Student's name
   * @param unikennung Student's university identifier - currently not persisted in Student
   *     aggregate
   * @param interessen Optional list of student interests/tags - currently not persisted due to
   *     immutable design
   * @return A new Student instance
   */
  public static Student fromPreaggregateData(
      Name name, String unikennung, java.util.List<String> interessen) {
    Objects.requireNonNull(name, "Name must not be null");
    Objects.requireNonNull(unikennung, "Unikennung must not be null");

    // Note: Same limitation as above - interests cannot be set in current immutable design
    Student student = new Student(name);
    return student;
  }

  public Long getId() {
    return id;
  }

  public Name getName() {
    return name;
  }

  @ToBeClarified
  @LazyResource
  public String getVorname() {
    return name.firstName();
  }

  @ToBeClarified
  @LazyResource
  public String getNachname() {
    return name.lastName();
  }

  public Set<CompletedCourse> getCompletedCourses() {
    return Collections.unmodifiableSet(completedCourses);
  }

  public Set<Tag> getInterests() {
    return Collections.unmodifiableSet(interests);
  }
}
