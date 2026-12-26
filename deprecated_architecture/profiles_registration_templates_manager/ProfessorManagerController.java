package de.hhu.javax.gameofadvistors.profiles_registration_templates_manager;

import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @deprecated This controller is part of the old architecture. For new code, use:
 *     de.hhu.javax.gameofadvistors.adapter.in.web.ProfessorController (future)
 */
@Deprecated
@Controller
public class ProfessorManagerController {

  @GetMapping("/profiles/profilseite_professor")
  @Secured("ROLE_PROFESSOR")
  public String profiles_profilseite_professor() {
    return "profiles/profilseite_professor";
  }

  @GetMapping("/registrierung/registrierung_professor")
  @Secured("ROLE_PROFESSOR")
  public String registrierung_seite_professor() {
    return "registrierung/registrierung_professor";
  }
}
