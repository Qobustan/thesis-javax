package de.hhu.javax.gameofadvistors.adapter.in.web;

import de.hhu.javax.gameofadvistors.application.ports.out.FileStoragePort;
import java.io.IOException;
import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** REST controller for user-scoped file upload, listing, and download. */
@RestController
public class UploadedFilesController {

  private final FileStoragePort fileStoragePort;

  public UploadedFilesController(FileStoragePort fileStoragePort) {
    this.fileStoragePort = fileStoragePort;
  }

  @PostMapping("/upload")
  public void annehmen(
      @RequestParam("datei") MultipartFile multipartFile,
      @AuthenticationPrincipal OAuth2User oauthUser) {
    String userLogin = requireLogin(oauthUser);
    try {
      fileStoragePort.storeFile(multipartFile, userLogin);
    } catch (IOException e) {
      throw new RuntimeException(
          "Failed to upload file: " + multipartFile.getOriginalFilename(), e);
    }
  }

  @GetMapping("/files")
  public List<String> listFiles(@AuthenticationPrincipal OAuth2User oauthUser) throws IOException {
    String userLogin = requireLogin(oauthUser);
    return fileStoragePort.listFiles(userLogin);
  }

  @GetMapping("/files/{filename}")
  public ResponseEntity<Resource> downloadFile(
      @PathVariable String filename, @AuthenticationPrincipal OAuth2User oauthUser)
      throws IOException {
    String userLogin = requireLogin(oauthUser);
    Resource resource = fileStoragePort.loadFile(filename, userLogin);
    return ResponseEntity.ok()
        .header(
            HttpHeaders.CONTENT_DISPOSITION,
            "attachment; filename=\"" + resource.getFilename() + "\"")
        .body(resource);
  }

  private String requireLogin(OAuth2User oauthUser) {
    if (oauthUser == null) {
      throw new IllegalStateException("User not authenticated");
    }
    String login = oauthUser.getAttribute("login");
    if (login == null || login.isBlank()) {
      throw new IllegalStateException("User login not available");
    }
    return login;
  }
}
