package de.hhu.javax.gameofadvistors.profiles_registration_templates_manager;

import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @deprecated This controller is part of the old architecture. For new code, use:
 *     de.hhu.javax.gameofadvistors.adapter.in.web.StudentController (future)
 */
@Deprecated
@Controller
public class StudentManagerController {

  @GetMapping("/profiles/profilseite_student")
  @Secured("ROLE_STUDENT")
  public String profiles_profilseite_student() {
    return "profiles/profilseite_student";
  }

  @GetMapping("/registrierung/registrierung_student")
  @Secured("ROLE_STUDENT")
  public String registrierung_seite_student() {
    return "registrierung/registrierung_student";
  }
}
