package de.hhu.javax.gameofadvistors.adapter.in.web.administrator;

import de.hhu.javax.gameofadvistors.application.service.ProfessorApplicationService;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Web adapter for administrative tasks such as assigning roles. */
@Controller
public class AdminTaskController {

  private static final Logger LOGGER = Logger.getLogger(AdminTaskController.class.getName());

  private final ProfessorApplicationService professorApplicationService;

  public AdminTaskController(ProfessorApplicationService professorApplicationService) {
    this.professorApplicationService = professorApplicationService;
  }

  @PostMapping("/administrator/giveProfessorRole")
  @Secured("ROLE_ADMIN")
  public String giveProfessorRole(@RequestParam("betreuerID") String betreuerIDStr) {
    try {
      Long betreuerId = Long.parseLong(betreuerIDStr.trim());
      professorApplicationService.assignProfessorRole(betreuerId);
    } catch (NumberFormatException e) {
      LOGGER.log(Level.WARNING, "Ungültige Betreuer-ID: " + betreuerIDStr);
      return "redirect:/profiles/profilseite_admin?error=invalid_id";
    } catch (IllegalArgumentException e) {
      LOGGER.log(Level.WARNING, e.getMessage());
      return "redirect:/profiles/profilseite_admin?error=not_found";
    }
    return "redirect:/profiles/profilseite_admin";
  }

  @PostMapping("/administrator/removeProfessorRole")
  @Secured("ROLE_ADMIN")
  public String removeProfessorRole(@RequestParam("betreuerID") String betreuerIDStr) {
    try {
      Long betreuerId = Long.parseLong(betreuerIDStr.trim());
      professorApplicationService.removeProfessorRole(betreuerId);
    } catch (NumberFormatException e) {
      LOGGER.log(Level.WARNING, "Ungültige Betreuer-ID: " + betreuerIDStr);
      return "redirect:/profiles/profilseite_admin?error=invalid_id";
    } catch (IllegalArgumentException e) {
      LOGGER.log(Level.WARNING, e.getMessage());
      return "redirect:/profiles/profilseite_admin?error=not_found";
    }
    return "redirect:/profiles/profilseite_admin";
  }
}
