package de.hhu.javax.gameofadvistors.adapter.out.filestorage;

import de.hhu.javax.gameofadvistors.application.ports.out.FileStoragePort;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * Adapter for handling file storage operations. Each user's files are stored in an isolated
 * subdirectory ({baseDir}/{userIdentifier}/), preventing cross-user file access. The base directory
 * can be mounted as a Docker volume for persistence.
 */
@Component
@ConfigurationProperties(prefix = "file.upload")
public class FileStorageAdapter implements FileStoragePort {

  private String directory = "./uploads";
  private Path baseUploadDirectory;

  public void setDirectory(String directory) {
    this.directory = directory;
  }

  private Path getBaseUploadDirectory() {
    if (baseUploadDirectory == null) {
      baseUploadDirectory = Paths.get(directory).toAbsolutePath().normalize();
      try {
        Files.createDirectories(baseUploadDirectory);
      } catch (IOException e) {
        throw new RuntimeException("Could not create upload directory: " + baseUploadDirectory, e);
      }
    }
    return baseUploadDirectory;
  }

  /**
   * Returns (and creates if necessary) the per-user subdirectory. The user identifier is validated
   * to prevent path-traversal attacks: only GitHub-safe characters (letters, digits, hyphens,
   * underscores, dots) are accepted.
   */
  private Path getUserDirectory(String userIdentifier) throws IOException {
    if (userIdentifier == null || !userIdentifier.matches("[a-zA-Z0-9_.\\-]+")) {
      throw new IllegalArgumentException("Invalid user identifier: " + userIdentifier);
    }
    Path userDir = getBaseUploadDirectory().resolve(userIdentifier).normalize();
    if (!userDir.startsWith(getBaseUploadDirectory())) {
      throw new IllegalArgumentException("Invalid user identifier: " + userIdentifier);
    }
    Files.createDirectories(userDir);
    return userDir;
  }

  /**
   * Resolves a filename inside the given user directory. The filename is sanitised to its last path
   * component and the resolved path is verified to stay within the user directory.
   */
  private Path resolveUserFile(Path userDir, String filename) {
    if (filename == null || filename.isEmpty()) {
      throw new IllegalArgumentException("Filename cannot be empty");
    }
    String sanitized = Path.of(filename).getFileName().toString();
    if (sanitized.isEmpty()) {
      throw new IllegalArgumentException("Invalid filename: " + filename);
    }
    Path resolved = userDir.resolve(sanitized).normalize();
    if (!resolved.startsWith(userDir)) {
      throw new IllegalArgumentException("Invalid filename: " + filename);
    }
    return resolved;
  }

  @Override
  public void storeFile(MultipartFile multipartFile, String userIdentifier) throws IOException {
    String originalFilename = multipartFile.getOriginalFilename();
    if (originalFilename == null || originalFilename.isEmpty()) {
      throw new IllegalArgumentException("Filename cannot be empty");
    }
    Path userDir = getUserDirectory(userIdentifier);
    Path targetLocation = resolveUserFile(userDir, "upload_" + originalFilename);
    multipartFile.transferTo(targetLocation);
  }

  @Override
  public void storeFile(MultipartFile multipartFile, String targetFileName, String userIdentifier)
      throws IOException {
    Path userDir = getUserDirectory(userIdentifier);
    Path targetLocation = resolveUserFile(userDir, targetFileName);
    multipartFile.transferTo(targetLocation);
  }

  @Override
  public List<String> listFiles(String userIdentifier) throws IOException {
    Path userDir = getUserDirectory(userIdentifier);
    if (!Files.exists(userDir)) {
      return List.of();
    }
    try (Stream<Path> stream = Files.list(userDir)) {
      return stream
          .filter(Files::isRegularFile)
          .map(p -> p.getFileName().toString())
          .sorted()
          .toList();
    }
  }

  @Override
  public Resource loadFile(String filename, String userIdentifier) throws IOException {
    Path userDir = getUserDirectory(userIdentifier);
    Path filePath = resolveUserFile(userDir, filename);
    Resource resource = new FileSystemResource(filePath);
    if (!resource.exists() || !resource.isReadable()) {
      throw new IOException("File not found or not readable: " + filename);
    }
    return resource;
  }
}
