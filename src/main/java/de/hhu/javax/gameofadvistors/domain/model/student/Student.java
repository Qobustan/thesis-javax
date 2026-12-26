package de.hhu.javax.gameofadvistors.domain.model.student;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateRoot;
import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** Pure domain entity without Spring Data annotations. Represents a Student in the domain model. */
@AggregateRoot
public class Student {

  private final Long id;
  private final Name name;
  private final Set<CompletedCourse> completedCourses;
  private final Set<Tag> interests;

  Student(Long id, Name name, Set<CompletedCourse> completedCourses, Set<Tag> interests) {
    this.id = id;
    this.name = name;
    this.completedCourses = completedCourses;
    this.interests = interests;
  }

  Student(Long id, Name name) {
    Objects.requireNonNull(name, "Student name may not be null!");
    this.id = id;
    this.name = name;
    this.completedCourses = new HashSet<>();
    this.interests = new HashSet<>();
  }

  Student(Name name) {
    Objects.requireNonNull(name, "Student name may not be null!");
    this.id = null;
    this.name = name;
    this.completedCourses = new HashSet<>();
    this.interests = new HashSet<>();
  }

  /**
   * Factory method to create a Student from primitive values. This encapsulates the creation of
   * value objects within the aggregate.
   *
   * @param firstName Student's first name
   * @param lastName Student's last name
   * @return A new Student instance
   */
  public static Student createStudent(String firstName, String lastName) {
    Objects.requireNonNull(firstName, "First name must not be null!");
    Objects.requireNonNull(lastName, "Last name must not be null!");
    return new Student(new Name(firstName, lastName));
  }

  /**
   * Factory method to create a Student from primitive values. This encapsulates the creation of
   * value objects within the aggregate.
   *
   * @param firstName Student's first name
   * @param lastName Student's last name
   * @param interestStrings List of interests as strings
   * @return A new Student instance
   */
  public static Student createFromRegistration(
      String firstName, String lastName, Set<String> interestStrings) {
    Objects.requireNonNull(firstName, "First name must not be null!");
    Objects.requireNonNull(lastName, "Last name must not be null!");

    Name name = new Name(firstName, lastName);

    Set<Tag> interests = new HashSet<>();
    if (interestStrings != null) {
      for (String interestString : interestStrings) {
        interests.add(new Tag(interestString));
      }
    }

    return new Student(null, name, new HashSet<>(), interests);
  }

  /**
   * Factory method to create a Student during registration, binding the GitHub user ID as the
   * primary key so that subsequent lookups by GitHub ID work correctly.
   *
   * @param githubId The GitHub user ID to use as the student's persistent ID
   * @param firstName Student's first name
   * @param lastName Student's last name
   * @param interestStrings Set of interests as strings
   * @return A new Student instance with the given GitHub ID
   */
  public static Student createFromRegistrationWithId(
      Long githubId, String firstName, String lastName, Set<String> interestStrings) {
    Objects.requireNonNull(githubId, "GitHub ID must not be null!");
    Objects.requireNonNull(firstName, "First name must not be null!");
    Objects.requireNonNull(lastName, "Last name must not be null!");

    Name name = new Name(firstName, lastName);

    Set<Tag> interests = new HashSet<>();
    if (interestStrings != null) {
      for (String interestString : interestStrings) {
        interests.add(new Tag(interestString));
      }
    }

    return new Student(githubId, name, new HashSet<>(), interests);
  }

  /**
   * Factory method for reconstructing a Student from persistence with an ID. This method is
   * intended for use by persistence mappers only.
   *
   * @param id The persistence ID
   * @param name Student's name
   * @param completedCourses Set of completed courses
   * @param interests Set of interests
   * @return A reconstructed Student instance
   */
  public static Student reconstructFromPersistence(
      Long id, Name name, Set<CompletedCourse> completedCourses, Set<Tag> interests) {
    return new Student(id, name, completedCourses, interests);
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

  /**
   * Returns the string values of all interests. Allows non-aggregate classes to access interest
   * values without directly depending on the Tag aggregate member.
   */
  public Set<String> getInterestValues() {
    Set<String> values = new HashSet<>();
    for (Tag tag : interests) {
      values.add(tag.value());
    }
    return Collections.unmodifiableSet(values);
  }

  /**
   * Returns the names of all completed courses. Allows non-aggregate classes to access course names
   * without directly depending on the CompletedCourse aggregate member.
   */
  public Set<String> getCompletedCourseNames() {
    Set<String> names = new HashSet<>();
    for (CompletedCourse course : completedCourses) {
      names.add(course.name());
    }
    return Collections.unmodifiableSet(names);
  }

  /** Returns a new Student with the given interest added. */
  public Student withAddedInterest(String interestValue) {
    Set<Tag> updated = new HashSet<>(interests);
    updated.add(new Tag(interestValue));
    return new Student(id, name, completedCourses, updated);
  }

  /** Returns a new Student with the given interest removed. */
  public Student withRemovedInterest(String interestValue) {
    Set<Tag> updated = new HashSet<>(interests);
    updated.removeIf(tag -> tag.value().equals(interestValue));
    return new Student(id, name, completedCourses, updated);
  }

  /** Returns a new Student with the given completed course added. */
  public Student withAddedCompletedCourse(String courseName) {
    Set<CompletedCourse> updated = new HashSet<>(completedCourses);
    updated.add(new CompletedCourse(courseName));
    return new Student(id, name, updated, interests);
  }

  /** Returns a new Student with the given completed course removed. */
  public Student withRemovedCompletedCourse(String courseName) {
    Set<CompletedCourse> updated = new HashSet<>(completedCourses);
    updated.removeIf(c -> c.name().equals(courseName));
    return new Student(id, name, updated, interests);
  }
}
