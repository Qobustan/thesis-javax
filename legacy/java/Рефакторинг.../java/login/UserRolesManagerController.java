package de.hhu.javax.gameofadvistors.authentification.login;

import static de.hhu.javax.gameofadvistors.authentification.login.UserRolesManagerService.*;

import de.hhu.javax.gameofadvistors.authentification.register.PreaggregateStudent;
import de.hhu.javax.gameofadvistors.authentification.security.AppUserService;
import de.hhu.javax.gameofadvistors.error.Error_controller;
import jakarta.validation.constraints.NotNull;
import java.util.Collection;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * @deprecated This controller is part of the old architecture. For new code, use:
 *     de.hhu.javax.gameofadvistors.adapter.in.web.LoginController (future)
 */
@Deprecated
// @Controller - Disabled to prevent ambiguous mapping with LoginController
public class UserRolesManagerController {

  private static final Logger LOGGER = Logger.getLogger(AppUserService.class.getName());

  @GetMapping("/post_login")
  public String postLogin(Authentication auth) {
    Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();

    String studentLogin = checkIfStudentIfFirstLogin(authorities);
    if (studentLogin != null) {
      return studentLogin;
    }

    String professorLogin = checkIfProfessorIfFirstLogin(authorities);
    if (professorLogin != null) {
      return professorLogin;
    }

    String adminLogin = checkIfAdminIfFirstLogin(authorities);
    if (adminLogin != null) {
      return adminLogin;
    }

    return finalCheckIfUnknown(authorities);
  }

  @PostMapping("/post_first_login_student")
  @Secured("ROLE_STUDENT")
  public String postFirstLoginStudent(
      @NotNull Model model, @NotNull PreaggregateStudent student, @NotNull Authentication auth) {

    model.addAttribute("firstname", student.getFirstname());
    model.addAttribute("lastname", student.getLastname());
    model.addAttribute("unikennung", student.getUnikennung());
    model.addAttribute("interessen", student.getInteressen());
    System.out.println(student.getInteressen());
    Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
    /*
     * [OAUTH2_USER, ROLE_STUDENT]
     */
    switch (authorities.toString()) {
      case "[OAUTH2_USER, ROLE_STUDENT]" -> {
        LOGGER.log(Level.FINEST, "Ein neuer Studenten hat sich angemeldet!");
        LOGGER.log(Level.INFO, "Daten validiert!");
      }
      case "[OAUTH2_USER, ROLE_ADMIN]" -> {
        LOGGER.log(Level.WARNING, "Ein neuer Administrator hat sich als Studenten angemeldet!");
        System.exit(3);
      }
      case "[OAUTH2_USER, ROLE_PROFESSOR]" -> {
        LOGGER.log(Level.SEVERE, "Ein neuer Professor hat sich als Studenten angemeldet!");
        System.exit(5);
      }
      default -> {
        LOGGER.log(Level.SEVERE, "Eine unbekannte Person hat sich als Studenten angemeldet!");
        LOGGER.log(Level.SEVERE, new Error_controller().unexpectable_error());
        System.exit(1);
      }
    }
    return "redirect:/profiles/profilseite_student";
  }

  @PostMapping("/post_first_login_professor")
  @Secured("ROLE_PROFESSOR")
  public String postFirstLoginProfessor(@NotNull Authentication auth) {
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
        LOGGER.log(Level.SEVERE, new Error_controller().unexpectable_error());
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
        LOGGER.log(Level.SEVERE, new Error_controller().unexpectable_error());
        System.exit(1);
      }
    }
    return "redirect:/profiles/profilseite_admin";
  }
}
