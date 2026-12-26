package de.hhu.javax.gameofadvistors.domain.model.professor;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMember;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations.AggregateMemberObjectInterface;
import jakarta.validation.constraints.NotBlank;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Value object representing an information file with metadata. Files can be PDF, ZIP, or Markdown
 * format, max size 10MB.
 */
@AggregateMember
@AggregateMemberObjectInterface(forArchUnit = true)
public record InformationFile(
    @NotBlank String title,
    String description, // Optional
    @NotBlank String fileName,
    @NotBlank String uploader,
    LocalDateTime uploadDate,
    FileType fileType) {

  public InformationFile {
    Objects.requireNonNull(title, "Title must not be null");
    Objects.requireNonNull(fileName, "File name must not be null");
    Objects.requireNonNull(uploader, "Uploader must not be null");
    Objects.requireNonNull(uploadDate, "Upload date must not be null");
    Objects.requireNonNull(fileType, "File type must not be null");

    if (title.isBlank()) {
      throw new IllegalArgumentException("Title must not be blank");
    }
    if (fileName.isBlank()) {
      throw new IllegalArgumentException("File name must not be blank");
    }
    if (uploader.isBlank()) {
      throw new IllegalArgumentException("Uploader must not be blank");
    }
  }

  /** Supported file types for information files. */
  @AggregateMemberObjectInterface(forArchUnit = true)
  public enum FileType {
    PDF(".pdf"),
    ZIP(".zip"),
    MARKDOWN(".md");

    private final String extension;

    FileType(String extension) {
      this.extension = extension;
    }

    public String getExtension() {
      return extension;
    }

    public static FileType fromFileName(String fileName) {
      if (fileName.toLowerCase().endsWith(".pdf")) {
        return PDF;
      } else if (fileName.toLowerCase().endsWith(".zip")) {
        return ZIP;
      } else if (fileName.toLowerCase().endsWith(".md")) {
        return MARKDOWN;
      }
      throw new IllegalArgumentException("Unsupported file type: " + fileName);
    }
  }
}
