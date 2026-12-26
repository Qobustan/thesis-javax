package de.hhu.javax.gameofadvistors.adapter.in.web.professor;

import de.hhu.javax.gameofadvistors.application.ports.out.FileStoragePort;
import de.hhu.javax.gameofadvistors.application.service.ProfessorApplicationService;
import de.hhu.javax.gameofadvistors.domain.model.professor.Professor;
import java.io.IOException;
import java.util.List;
import java.util.stream.StreamSupport;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * Web adapter for Professor profile and registration pages. Part of the Onion Architecture's
 * adapter layer.
 */
@Controller
public class ProfessorController {

  private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024; // 10 MB

  private final ProfessorApplicationService professorApplicationService;
  private final FileStoragePort fileStoragePort;

  public ProfessorController(
      ProfessorApplicationService professorApplicationService, FileStoragePort fileStoragePort) {
    this.professorApplicationService = professorApplicationService;
    this.fileStoragePort = fileStoragePort;
  }

  @GetMapping("/profiles/profilseite_professor")
  @Secured("ROLE_PROFESSOR")
  public String profiles_profilseite_professor(
      Model model, @AuthenticationPrincipal OAuth2User oauthUser) {
    Long professorId = getLongAttribute(oauthUser);
    if (professorId != null) {
      professorApplicationService
          .loadProfessor(professorId)
          .ifPresent(
              professor -> {
                model.addAttribute("professor", professor);
                model.addAttribute("vorname", professor.getFirstName());
                model.addAttribute("nachname", professor.getName());
                model.addAttribute("email", professor.getEmailAddress());
                model.addAttribute(
                    "fachgebiete", professor.getSubjectTagValues().stream().sorted().toList());
                model.addAttribute("schwerpunkte", List.of());
                model.addAttribute("topics", professor.getTopicTitles());
                model.addAttribute(
                    "profileLinks", professor.getProfileLinks().stream().toList());
              });
    }
    return "profiles/profilseite_professor";
  }

  @GetMapping("/registrierung/registrierung_professor")
  @Secured("ROLE_PROFESSOR")
  public String registrierung_seite_professor(@AuthenticationPrincipal OAuth2User oauthUser) {
    Long id = getLongAttribute(oauthUser);
    if (id != null && professorApplicationService.loadProfessor(id).isPresent()) {
      return "redirect:/profiles/profilseite_professor";
    }
    return "registrierung/registrierung_professor";
  }

  @PostMapping("/professor/addFachgebiet")
  @Secured("ROLE_PROFESSOR")
  public String addFachgebiet(
      @RequestParam("fachgebiet") String fachgebiet,
      @AuthenticationPrincipal OAuth2User oauthUser) {
    Long professorId = getLongAttribute(oauthUser);
    if (professorId != null && !fachgebiet.isBlank()) {
      professorApplicationService.addSubjectTag(professorId, fachgebiet.trim());
    }
    return "redirect:/profiles/profilseite_professor";
  }

  @PostMapping("/professor/removeFachgebiet")
  @Secured("ROLE_PROFESSOR")
  public String removeFachgebiet(
      @RequestParam("fachgebiet") String fachgebiet,
      @AuthenticationPrincipal OAuth2User oauthUser) {
    Long professorId = getLongAttribute(oauthUser);
    if (professorId != null) {
      professorApplicationService.removeSubjectTag(professorId, fachgebiet);
    }
    return "redirect:/profiles/profilseite_professor";
  }

  @PostMapping("/professor/addSchwerpunkt")
  @Secured("ROLE_PROFESSOR")
  public String addSchwerpunkt(
      @RequestParam("schwerpunkt") String schwerpunkt,
      @AuthenticationPrincipal OAuth2User oauthUser) {
    Long professorId = getLongAttribute(oauthUser);
    if (professorId != null && !schwerpunkt.isBlank()) {
      professorApplicationService.addSubjectTag(professorId, schwerpunkt.trim());
    }
    return "redirect:/profiles/profilseite_professor";
  }

  @PostMapping("/professor/removeSchwerpunkt")
  @Secured("ROLE_PROFESSOR")
  public String removeSchwerpunkt(
      @RequestParam("schwerpunkt") String schwerpunkt,
      @AuthenticationPrincipal OAuth2User oauthUser) {
    Long professorId = getLongAttribute(oauthUser);
    if (professorId != null) {
      professorApplicationService.removeSubjectTag(professorId, schwerpunkt);
    }
    return "redirect:/profiles/profilseite_professor";
  }

  @PostMapping("/professor/addTopic")
  @Secured("ROLE_PROFESSOR")
  public String addTopic(
      @RequestParam("topic") String topic, @AuthenticationPrincipal OAuth2User oauthUser) {
    Long professorId = getLongAttribute(oauthUser);
    if (professorId != null && !topic.isBlank()) {
      professorApplicationService.addTopic(professorId, topic.trim());
    }
    return "redirect:/profiles/profilseite_professor";
  }

  @PostMapping("/professor/removeTopic")
  @Secured("ROLE_PROFESSOR")
  public String removeTopic(
      @RequestParam("topic") String topic, @AuthenticationPrincipal OAuth2User oauthUser) {
    Long professorId = getLongAttribute(oauthUser);
    if (professorId != null) {
      professorApplicationService.removeTopic(professorId, topic);
    }
    return "redirect:/profiles/profilseite_professor";
  }

  @PostMapping("/professor/addLink")
  @Secured("ROLE_PROFESSOR")
  public String addLink(
      @RequestParam("url") String url,
      @RequestParam("displayText") String displayText,
      @AuthenticationPrincipal OAuth2User oauthUser) {
    Long professorId = getLongAttribute(oauthUser);
    if (professorId != null && !url.isBlank() && !displayText.isBlank()) {
      professorApplicationService.addProfileLink(professorId, url.trim(), displayText.trim());
    }
    return "redirect:/profiles/profilseite_professor";
  }

  @PostMapping("/professor/removeLink")
  @Secured("ROLE_PROFESSOR")
  public String removeLink(
      @RequestParam("url") String url, @AuthenticationPrincipal OAuth2User oauthUser) {
    Long professorId = getLongAttribute(oauthUser);
    if (professorId != null) {
      professorApplicationService.removeProfileLink(professorId, url);
    }
    return "redirect:/profiles/profilseite_professor";
  }

  @GetMapping("/professoren")
  public String browseProfessoren(
      Model model, @RequestParam(value = "tag", required = false) String tagFilter) {
    Iterable<Professor> allProfessors = professorApplicationService.findAllProfessors();
    List<Professor> professorList =
        StreamSupport.stream(allProfessors.spliterator(), false).toList();

    if (tagFilter != null && !tagFilter.isBlank()) {
      String filterLower = tagFilter.toLowerCase();
      professorList =
          professorList.stream()
              .filter(
                  p ->
                      p.getSubjectTagValues().stream()
                          .anyMatch(v -> v.toLowerCase().contains(filterLower)))
              .toList();
      model.addAttribute("tagFilter", tagFilter);
    }

    model.addAttribute("professoren", professorList);
    return "professoren/alle_professoren";
  }

  @PostMapping("/professor/uploadCv")
  @Secured("ROLE_PROFESSOR")
  public String uploadCv(
      @RequestParam("cv") MultipartFile file,
      @RequestParam(value = "title", required = false) String title,
      @RequestParam(value = "description", required = false) String description,
      @AuthenticationPrincipal OAuth2User oauthUser) {
    Long professorId = getLongAttribute(oauthUser);
    if (professorId == null || file == null || file.isEmpty()) {
      return "redirect:/profiles/profilseite_professor";
    }
    if (file.getSize() > MAX_FILE_SIZE_BYTES) {
      return "redirect:/profiles/profilseite_professor?error=file_too_large";
    }
    String originalFilename = file.getOriginalFilename();
    if (originalFilename == null || originalFilename.isBlank()) {
      return "redirect:/profiles/profilseite_professor";
    }

    String fileExt = originalFilename.toLowerCase();
    String fileTypeStr;
    if (fileExt.endsWith(".pdf")) {
      fileTypeStr = "PDF";
    } else if (fileExt.endsWith(".zip")) {
      fileTypeStr = "ZIP";
    } else if (fileExt.endsWith(".md")) {
      fileTypeStr = "MARKDOWN";
    } else {
      return "redirect:/profiles/profilseite_professor?error=unsupported_type";
    }

    String storedTitle = (title != null && !title.isBlank()) ? title.trim() : originalFilename;
    String storedName = professorId + "_" + originalFilename;
    String uploaderLogin = oauthUser.getAttribute("login");
    if (uploaderLogin == null) {
      uploaderLogin = "unknown";
    }

    try {
      fileStoragePort.storeFile(file, storedName, uploaderLogin);
      professorApplicationService.addProfileFile(
          professorId, storedTitle, description, storedName, uploaderLogin, fileTypeStr);
    } catch (IOException e) {
      return "redirect:/profiles/profilseite_professor?error=upload_failed";
    }
    return "redirect:/profiles/profilseite_professor";
  }

  private Long getLongAttribute(OAuth2User user) {
    if (user == null) {
      return null;
    }
    Object value = user.getAttribute("id");
    return switch (value) {
      case null -> null;
      case Long l -> l;
      case Integer i -> i.longValue();
      case String s -> {
        try {
          yield Long.parseLong(s);
        } catch (NumberFormatException e) {
          yield null;
        }
      }
      default -> null;
    };
  }
}
