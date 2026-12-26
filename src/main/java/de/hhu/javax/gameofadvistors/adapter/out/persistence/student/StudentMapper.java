package de.hhu.javax.gameofadvistors.adapter.out.persistence.student;

import de.hhu.javax.gameofadvistors.domain.model.student.CompletedCourse;
import de.hhu.javax.gameofadvistors.domain.model.student.Name;
import de.hhu.javax.gameofadvistors.domain.model.student.Student;
import de.hhu.javax.gameofadvistors.domain.model.student.Tag;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Type-safe mapper between domain Student and persistence StudentEntity. This mapper avoids
 * reflection and uses direct access to domain objects.
 */
@AggregateMember
class StudentMapper {

  /**
   * Converts domain Student to persistence StudentEntity.
   *
   * @param student The domain student
   * @return The persistence entity
   */
  public static StudentEntity toEntity(Student student) {
    String firstName = student.getName().firstName();
    String lastName = student.getName().lastName();

    Set<String> completedCourseNames =
        student.getCompletedCourses().stream()
            .map(CompletedCourse::name)
            .collect(Collectors.toSet());

    Set<String> interestStrings =
        student.getInterests().stream().map(Tag::value).collect(Collectors.toSet());

    return new StudentEntity(
        student.getId(), firstName, lastName, completedCourseNames, interestStrings);
  }

  /**
   * Converts persistence StudentEntity to domain Student.
   *
   * @param entity The persistence entity
   * @return The domain student
   */
  public static Student toDomain(StudentEntity entity) {
    Name name = new Name(entity.getFirstName(), entity.getLastName());

    Set<CompletedCourse> completedCourses =
        entity.getCompletedCourses().stream().map(CompletedCourse::new).collect(Collectors.toSet());

    Set<Tag> interests = entity.getInterests().stream().map(Tag::new).collect(Collectors.toSet());

    return Student.reconstructFromPersistence(entity.getId(), name, completedCourses, interests);
  }
}
