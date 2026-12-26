package de.hhu.javax.gameofadvistors.application.ports.out;

import java.io.IOException;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

/**
 * Output port for file storage operations in Onion Architecture. This port is implemented by the
 * file storage adapter. All operations are scoped to a specific user so that each user can access
 * only their own files.
 */
public interface FileStoragePort {

  /**
   * Stores an uploaded file in the user's personal storage directory.
   *
   * @param multipartFile the file to store
   * @param userIdentifier the identifier of the owning user (e.g. GitHub login)
   * @throws IOException if the file cannot be stored
   */
  void storeFile(MultipartFile multipartFile, String userIdentifier) throws IOException;

  /**
   * Stores an uploaded file with a specific target name in the user's personal storage directory.
   *
   * @param multipartFile the file to store
   * @param targetFileName the name to use when storing the file
   * @param userIdentifier the identifier of the owning user (e.g. GitHub login)
   * @throws IOException if the file cannot be stored
   */
  void storeFile(MultipartFile multipartFile, String targetFileName, String userIdentifier)
      throws IOException;

  /**
   * Lists the file names stored for the given user.
   *
   * @param userIdentifier the identifier of the owning user
   * @return list of file names (not full paths)
   * @throws IOException if the directory cannot be read
   */
  List<String> listFiles(String userIdentifier) throws IOException;

  /**
   * Loads a file that belongs to the given user. Throws an exception if the file does not exist or
   * the path resolves outside the user's directory (path-traversal guard).
   *
   * @param filename the name of the file to load
   * @param userIdentifier the identifier of the owning user
   * @return a readable Spring {@link Resource}
   * @throws IOException if the file cannot be read or does not belong to the user
   */
  Resource loadFile(String filename, String userIdentifier) throws IOException;
}
