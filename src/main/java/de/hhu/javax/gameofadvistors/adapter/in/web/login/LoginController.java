package de.hhu.javax.gameofadvistors.adapter.in.web.login;

import static de.hhu.javax.gameofadvistors.application.service.UserRolesApplicationService.*;

import de.hhu.javax.gameofadvistors.adapter.in.web.dto.StudentRegistrationDto;
import de.hhu.javax.gameofadvistors.application.service.ProfessorApplicationService;
import de.hhu.javax.gameofadvistors.application.service.StudentApplicationService;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Web adapter for login and post-login routing. Part of the Onion Architecture's adapter layer. */
@Controller
public class LoginController {

  private static final Logger LOGGER = Logger.getLogger(LoginController.class.getName());
  private final StudentApplicationService studentApplicationService;
  private final ProfessorApplicationService professorApplicationService;

  public LoginController(
      StudentApplicationService studentApplicationService,
      ProfessorApplicationService professorApplicationService) {
    this.studentApplicationService = studentApplicationService;
    this.professorApplicationService = professorApplicationService;
  }

  @GetMapping("/post_login")
  public String postLogin(
      Authentication auth, @AuthenticationPrincipal OAuth2User oauthUser) {
    Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
    Long id = getLongAttribute(oauthUser);

    boolean isStudent =
        authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));
    if (isStudent) {
      if (id != null && studentApplicationService.loadStudent(id).isPresent()) {
        return "forward:/profiles/profilseite_student";
      }
      return "forward:/registrierung/registrierung_student";
    }

    boolean isProfessor =
        authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_PROFESSOR"));
    if (isProfessor) {
      if (id != null && professorApplicationService.loadProfessor(id).isPresent()) {
        return "forward:/profiles/profilseite_professor";
      }
      return "forward:/registrierung/registrierung_professor";
    }

    String adminLogin = checkIfAdminIfFirstLogin(authorities);
    if (adminLogin != null) {
      return adminLogin;
    }

    return finalCheckIfUnknown(authorities);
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

  @PostMapping("/post_first_login_student")
  @Secured("ROLE_STUDENT")
  public String postFirstLoginStudent(
      @NotNull Model model,
      @NotNull StudentRegistrationDto registrationDto,
      @NotNull Authentication auth,
      @AuthenticationPrincipal OAuth2User oauthUser) {

    Long githubId = getLongAttribute(oauthUser);
    if (githubId == null) {
      LOGGER.log(Level.SEVERE, "GitHub-ID ist null; Registrierung abgebrochen.");
      return "redirect:/error_unknown";
    }

    model.addAttribute("firstname", registrationDto.getFirstname());
    model.addAttribute("lastname", registrationDto.getLastname());
    model.addAttribute("unikennung", registrationDto.getUnikennung());
    model.addAttribute("interessen", registrationDto.getInteressen());
    LOGGER.log(Level.FINE, "Student registration interests: {0}", registrationDto.getInteressen());

    // Create student using application service, binding the GitHub user ID as the persistent ID
    studentApplicationService.createStudentFromRegistration(
        githubId,
        registrationDto.getFirstname(),
        registrationDto.getLastname(),
        registrationDto.getUnikennung(),
        registrationDto.getInteressen());

    Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
    /*
     * [OAUTH2_USER, ROLE_STUDENT]
     */
    switch (authorities.toString()) {
      case "[OAUTH2_USER, ROLE_STUDENT]" -> {
        LOGGER.log(Level.FINEST, "Ein neuer Student hat sich angemeldet!");
        LOGGER.log(Level.INFO, "Daten validiert!");
      }
      case "[OAUTH2_USER, ROLE_ADMIN]" -> {
        LOGGER.log(Level.WARNING, "Ein neuer Administrator hat sich als Student angemeldet!");
        System.exit(3);
      }
      case "[OAUTH2_USER, ROLE_PROFESSOR]" -> {
        LOGGER.log(Level.SEVERE, "Ein neuer Professor hat sich als Student angemeldet!");
        System.exit(5);
      }
      default -> {
        LOGGER.log(Level.SEVERE, "Eine unbekannte Person hat sich als Student angemeldet!");
        LOGGER.log(Level.SEVERE, new ErrorController().unexpectable_error());
        System.exit(1);
      }
    }
    return "redirect:/profiles/profilseite_student";
  }

  @PostMapping("/post_first_login_professor")
  @Secured("ROLE_PROFESSOR")
  public String postFirstLoginProfessor(
      @NotNull Authentication auth,
      @RequestParam(value = "firstname", required = false) String firstname,
      @RequestParam(value = "lastname", required = false) String lastname,
      @RequestParam(value = "email", required = false) String email,
      @RequestParam(value = "fachgebiete", required = false) List<String> fachgebiete,
      @RequestParam(value = "otherFachgebiet", required = false) String otherFachgebiet,
      @RequestParam(value = "topics", required = false) String topicsStr,
      @AuthenticationPrincipal OAuth2User oauthUser) {

    Long githubId = getLongAttribute(oauthUser);
    if (githubId == null) {
      LOGGER.log(Level.SEVERE, "GitHub-ID ist null; Professor-Registrierung abgebrochen.");
      return "redirect:/error_unknown";
    }

    // Only create professor if not already registered
    if (professorApplicationService.loadProfessor(githubId).isEmpty()) {
      if (firstname == null || firstname.isBlank() || lastname == null || lastname.isBlank()) {
        LOGGER.log(Level.WARNING, "Professor-Registrierung: Pflichtfelder fehlen.");
        return "redirect:/registrierung/registrierung_professor?error=missing_fields";
      }

      List<String> allTags = new ArrayList<>();
      if (fachgebiete != null) {
        allTags.addAll(fachgebiete);
      }
      if (otherFachgebiet != null && !otherFachgebiet.isBlank()) {
        allTags.add(otherFachgebiet.trim());
      }

      List<String> topicList = new ArrayList<>();
      if (topicsStr != null && !topicsStr.isBlank()) {
        Arrays.stream(topicsStr.split(","))
            .map(String::trim)
            .filter(s -> !s.isEmpty())
            .forEach(topicList::add);
      }

      try {
        professorApplicationService.createProfessorFromRegistration(
            githubId, firstname.trim(), lastname.trim(), email, allTags, topicList);
      } catch (Exception e) {
        LOGGER.log(Level.SEVERE, "Fehler beim Anlegen des Professors: " + e.getMessage());
      }
    }

    Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
    /*
     * [OAUTH2_USER, ROLE_PROFESSOR]
     */
    switch (authorities.toString()) {
      case "[OAUTH2_USER, ROLE_PROFESSOR]" -> {
        LOGGER.log(Level.FINEST, "Ein neuer Professor hat sich angemeldet!");
        LOGGER.log(Level.INFO, "Daten validiert!");
      }
      case "[OAUTH2_USER, ROLE_ADMIN]" -> {
        LOGGER.log(Level.WARNING, "Ein neuer Administrator hat sich als Professor angemeldet!");
        System.exit(3);
      }
      case "[OAUTH2_USER, ROLE_STUDENT]" -> {
        LOGGER.log(Level.SEVERE, "Ein neuer Studenten hat sich als Professor angemeldet!");
        System.exit(5);
      }
      default -> {
        LOGGER.log(Level.SEVERE, "Eine unbekannte Person hat sich als Professor angemeldet!");
        LOGGER.log(Level.SEVERE, new ErrorController().unexpectable_error());
        System.exit(1);
      }
    }
    return "redirect:/profiles/profilseite_professor";
  }

  @PostMapping("/post_first_login_administrator")
  @Secured("ROLE_ADMIN")
  public String postFirstLoginAdmin(@NotNull Authentication auth) {
    Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
    /*
     * [OAUTH2_USER, ROLE_STUDENT]
     */
    switch (authorities.toString()) {
      case "[OAUTH2_USER, ROLE_ADMIN]" -> {
        LOGGER.log(Level.FINEST, "Ein neuer Administrator hat sich angemeldet!");
        LOGGER.log(Level.INFO, "Daten validiert!");
        return "redirect:/profiles/profilseite_admin";
      }
      case "[OAUTH2_USER, ROLE_STUDENT]" -> {
        LOGGER.log(Level.SEVERE, "Ein neuer Studenten hat sich als Administrator angemeldet!");
        System.exit(3);
      }
      case "[OAUTH2_USER, ROLE_PROFESSOR]" -> {
        LOGGER.log(Level.SEVERE, "Ein neuer Professor hat sich als Administrator angemeldet!");
        System.exit(5);
      }
      default -> {
        LOGGER.log(Level.SEVERE, "Eine unbekannte Person hat sich als Administrator angemeldet!");
        LOGGER.log(Level.SEVERE, new ErrorController().unexpectable_error());
        System.exit(1);
      }
    }
    return "redirect:/profiles/profilseite_admin";
  }
}
