package de.hhu.javax.gameofadvistors.adapter.in.web.student;

import de.hhu.javax.gameofadvistors.application.service.ProfessorApplicationService;
import de.hhu.javax.gameofadvistors.application.service.StudentApplicationService;
import de.hhu.javax.gameofadvistors.domain.model.professor.Professor;
import de.hhu.javax.gameofadvistors.domain.model.student.Student;
import java.util.List;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Web adapter for Student profile and registration pages. Part of the Onion Architecture's adapter
 * layer.
 */
@Controller
public class StudentController {

  private final StudentApplicationService studentApplicationService;
  private final ProfessorApplicationService professorApplicationService;

  public StudentController(
      StudentApplicationService studentApplicationService,
      ProfessorApplicationService professorApplicationService) {
    this.studentApplicationService = studentApplicationService;
    this.professorApplicationService = professorApplicationService;
  }

  @GetMapping("/profiles/profilseite_student")
  @Secured("ROLE_STUDENT")
  public String profiles_profilseite_student(
      Model model, @AuthenticationPrincipal OAuth2User oauthUser) {
    Long studentId = getLongAttribute(oauthUser);
    if (studentId != null) {
      studentApplicationService
          .loadStudent(studentId)
          .ifPresent(
              student -> {
                model.addAttribute("vorname", student.getVorname());
                model.addAttribute("nachname", student.getNachname());
                model.addAttribute(
                    "interessen", student.getInterestValues().stream().sorted().toList());
                model.addAttribute(
                    "module", student.getCompletedCourseNames().stream().sorted().toList());
              });
    }
    return "profiles/profilseite_student";
  }

  @GetMapping("/registrierung/registrierung_student")
  @Secured("ROLE_STUDENT")
  public String registrierung_seite_student(@AuthenticationPrincipal OAuth2User oauthUser) {
    Long id = getLongAttribute(oauthUser);
    if (id != null && studentApplicationService.loadStudent(id).isPresent()) {
      return "redirect:/profiles/profilseite_student";
    }
    return "registrierung/registrierung_student";
  }

  @GetMapping("/matching")
  @Secured("ROLE_STUDENT")
  public String matching(Model model, @AuthenticationPrincipal OAuth2User oauthUser) {
    Long studentId = getLongAttribute(oauthUser);
    if (studentId != null) {
      Student student = studentApplicationService.loadStudent(studentId).orElse(null);
      if (student != null) {
        List<Professor> matches =
            professorApplicationService.findMatchingProfessors(
                student.getInterestValues(), student.getCompletedCourseNames());
        model.addAttribute("matches", matches);
        model.addAttribute("interessen", student.getInterestValues());
      }
    }
    return "student/matching";
  }

  @PostMapping("/student/addInteresse")
  @Secured("ROLE_STUDENT")
  public String addInteresse(
      @RequestParam("interesse") String interesse,
      @AuthenticationPrincipal OAuth2User oauthUser) {
    Long studentId = getLongAttribute(oauthUser);
    if (studentId != null && !interesse.isBlank()) {
      studentApplicationService.addInterest(studentId, interesse.trim());
    }
    return "redirect:/profiles/profilseite_student";
  }

  @PostMapping("/student/removeInteresse")
  @Secured("ROLE_STUDENT")
  public String removeInteresse(
      @RequestParam("interesse") String interesse,
      @AuthenticationPrincipal OAuth2User oauthUser) {
    Long studentId = getLongAttribute(oauthUser);
    if (studentId != null) {
      studentApplicationService.removeInterest(studentId, interesse);
    }
    return "redirect:/profiles/profilseite_student";
  }

  @PostMapping("/student/addModule")
  @Secured("ROLE_STUDENT")
  public String addModule(
      @RequestParam("modul") String modul,
      @AuthenticationPrincipal OAuth2User oauthUser) {
    Long studentId = getLongAttribute(oauthUser);
    if (studentId != null && !modul.isBlank()) {
      studentApplicationService.addCompletedCourse(studentId, modul.trim());
    }
    return "redirect:/profiles/profilseite_student";
  }

  @PostMapping("/student/removeModule")
  @Secured("ROLE_STUDENT")
  public String removeModule(
      @RequestParam("modul") String modul,
      @AuthenticationPrincipal OAuth2User oauthUser) {
    Long studentId = getLongAttribute(oauthUser);
    if (studentId != null) {
      studentApplicationService.removeCompletedCourse(studentId, modul);
    }
    return "redirect:/profiles/profilseite_student";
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
