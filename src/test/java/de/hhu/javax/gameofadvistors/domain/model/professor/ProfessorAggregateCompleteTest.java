package de.hhu.javax.gameofadvistors.domain.model.professor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDateTime;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProfessorAggregateCompleteTest {

  @Test
  @DisplayName("Email value object validates format")
  void testEmailValidation() {
    // Valid email
    Email email = new Email("professor@hhu.de");
    assertThat(email.address()).isEqualTo("professor@hhu.de");

    // Invalid - no @
    assertThatThrownBy(() -> new Email("invalidemail"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Invalid email address format");

    // Invalid - blank
    assertThatThrownBy(() -> new Email("")).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("SubjectTag value object validates content")
  void testSubjectTagValidation() {
    SubjectTag tag = new SubjectTag("Compilerbau");
    assertThat(tag.value()).isEqualTo("Compilerbau");

    assertThatThrownBy(() -> new SubjectTag("")).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("WebLink requires URL and display text")
  void testWebLinkCreation() {
    WebLink link = new WebLink("https://hhu.de", "HHU Homepage");
    assertThat(link.url()).isEqualTo("https://hhu.de");
    assertThat(link.displayText()).isEqualTo("HHU Homepage");

    assertThatThrownBy(() -> new WebLink("", "text")).isInstanceOf(IllegalArgumentException.class);
    assertThatThrownBy(() -> new WebLink("url", "")).isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("InformationFile contains all metadata")
  void testInformationFileCreation() {
    LocalDateTime now = LocalDateTime.now();
    InformationFile file =
        new InformationFile(
            "Betreuungsleitfaden",
            "Guidelines for thesis supervision",
            "guide.pdf",
            "Prof. Müller",
            now,
            InformationFile.FileType.PDF);

    assertThat(file.title()).isEqualTo("Betreuungsleitfaden");
    assertThat(file.description()).isEqualTo("Guidelines for thesis supervision");
    assertThat(file.fileName()).isEqualTo("guide.pdf");
    assertThat(file.uploader()).isEqualTo("Prof. Müller");
    assertThat(file.uploadDate()).isEqualTo(now);
    assertThat(file.fileType()).isEqualTo(InformationFile.FileType.PDF);
  }

  @Test
  @DisplayName("FileType can be determined from filename")
  void testFileTypeFromFilename() {
    assertThat(InformationFile.FileType.fromFileName("doc.pdf"))
        .isEqualTo(InformationFile.FileType.PDF);
    assertThat(InformationFile.FileType.fromFileName("archive.zip"))
        .isEqualTo(InformationFile.FileType.ZIP);
    assertThat(InformationFile.FileType.fromFileName("readme.md"))
        .isEqualTo(InformationFile.FileType.MARKDOWN);

    assertThatThrownBy(() -> InformationFile.FileType.fromFileName("doc.txt"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Unsupported file type");
  }

  @Test
  @DisplayName("Topic requires title but description is optional")
  void testTopicCreation() {
    Topic topic =
        new Topic(
            "Entwicklung eines Parsergenerators in Rust",
            "Detaillierte Beschreibung...",
            Set.of("Compilerbau"),
            Set.of(),
            Set.of(),
            Set.of(new SubjectTag("Rust"), new SubjectTag("Compilerbau")));

    assertThat(topic.getTitle()).isEqualTo("Entwicklung eines Parsergenerators in Rust");
    assertThat(topic.getDescription()).isEqualTo("Detaillierte Beschreibung...");
    assertThat(topic.getRequiredCourses()).containsExactly("Compilerbau");
    assertThat(topic.getSubjectTags())
        .containsExactlyInAnyOrder(new SubjectTag("Rust"), new SubjectTag("Compilerbau"));

    // Description can be null
    Topic topicWithoutDesc = new Topic("Title", null, Set.of(), Set.of(), Set.of(), Set.of());
    assertThat(topicWithoutDesc.getDescription()).isNull();

    // Title cannot be blank
    assertThatThrownBy(() -> new Topic("", null, Set.of(), Set.of(), Set.of(), Set.of()))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("Topic checks if student meets course requirements")
  void testTopicMeetsRequirements() {
    Topic topic =
        new Topic(
            "Parser in Rust",
            null,
            Set.of("Compilerbau", "Programmierung"),
            Set.of(),
            Set.of(),
            Set.of());

    // Student has all required courses
    assertThat(topic.meetsRequirements(Set.of("Compilerbau", "Programmierung", "Mathe"))).isTrue();

    // Student missing one course
    assertThat(topic.meetsRequirements(Set.of("Compilerbau"))).isFalse();

    // Topic with no requirements
    Topic noReqTopic = new Topic("Free Topic", null, Set.of(), Set.of(), Set.of(), Set.of());
    assertThat(noReqTopic.meetsRequirements(Set.of())).isTrue();
  }

  @Test
  @DisplayName("Professor aggregate includes all profile information")
  void testProfessorWithCompleteProfile() {
    Email email = new Email("prof@hhu.de");
    SubjectTag tag1 = new SubjectTag("Compilerbau");
    SubjectTag tag2 = new SubjectTag("Formale Methoden");

    LocalDateTime now = LocalDateTime.now();
    InformationFile file =
        new InformationFile(
            "Guidelines",
            "Supervision guidelines",
            "guide.pdf",
            "Prof. Müller",
            now,
            InformationFile.FileType.PDF);

    WebLink link = new WebLink("https://example.com", "Personal Page");

    Topic topic =
        new Topic(
            "Thesis Topic", "Description", Set.of("Compilerbau"), Set.of(), Set.of(), Set.of(tag1));

    Professor prof =
        Professor.createProfessorWithDetails(
            "Max", "Müller", email, Set.of(tag1, tag2), Set.of(file), Set.of(link), Set.of(topic));

    assertThat(prof.getFirstName()).isEqualTo("Max");
    assertThat(prof.getName()).isEqualTo("Müller");
    assertThat(prof.getEmail()).isEqualTo(email);
    assertThat(prof.getSubjectTags()).containsExactlyInAnyOrder(tag1, tag2);
    assertThat(prof.getProfileFiles()).containsExactly(file);
    assertThat(prof.getProfileLinks()).containsExactly(link);
    assertThat(prof.getTopics()).containsExactly(topic);
  }

  @Test
  @DisplayName("Professor aggregate returns unmodifiable collections")
  void testProfessorCollectionsAreUnmodifiable() {
    Professor prof = Professor.createNewProfessor("Max", "Müller");

    assertThatThrownBy(() -> prof.getSubjectTags().add(new SubjectTag("test")))
        .isInstanceOf(UnsupportedOperationException.class);
    assertThatThrownBy(() -> prof.getTopics().clear())
        .isInstanceOf(UnsupportedOperationException.class);
  }

  @Test
  @DisplayName("Professor finds matching topics based on student interests and courses")
  void testProfessorFindMatchingTopics() {
    SubjectTag rust = new SubjectTag("Rust");
    SubjectTag compiler = new SubjectTag("Compilerbau");

    Topic topic1 =
        new Topic(
            "Parser in Rust",
            null,
            Set.of("Compilerbau"),
            Set.of(),
            Set.of(),
            Set.of(rust, compiler));

    Topic topic2 =
        new Topic(
            "Web Framework",
            null,
            Set.of("Web Engineering"),
            Set.of(),
            Set.of(),
            Set.of(new SubjectTag("Web")));

    Professor prof =
        Professor.createProfessorWithDetails(
            "Max",
            "Müller",
            null,
            Set.of(rust, compiler),
            Set.of(),
            Set.of(),
            Set.of(topic1, topic2));

    // Student interested in Rust and has Compilerbau
    Set<Topic> matches =
        prof.findMatchingTopics(Set.of("Rust", "Java"), Set.of("Compilerbau", "Mathe"));

    assertThat(matches).containsExactly(topic1);

    // Student with Web interest and Web Engineering course
    Set<Topic> webMatches = prof.findMatchingTopics(Set.of("Web"), Set.of("Web Engineering"));

    assertThat(webMatches).containsExactly(topic2);

    // Student without required courses
    Set<Topic> noMatches =
        prof.findMatchingTopics(
            Set.of("Rust"), Set.of("Mathe") // Missing Compilerbau
            );

    assertThat(noMatches).isEmpty();
  }
}
