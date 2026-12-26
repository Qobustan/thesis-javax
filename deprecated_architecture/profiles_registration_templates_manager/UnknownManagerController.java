package de.hhu.javax.gameofadvistors.profiles_registration_templates_manager;

import java.util.logging.Logger;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @deprecated This controller is part of the old architecture. For new code, use:
 *     de.hhu.javax.gameofadvistors.adapter.in.web.UnknownController (future)
 */
@Deprecated
@Controller
public class UnknownManagerController {
  @GetMapping("/profiles/profilseite_unknown")
  @Secured("ROLE_UNKNOWN")
  public String profiles_profilseite_unknown() {
    Logger.getAnonymousLogger().warning("Unknown role");
    return "redirect:/error_unknown";
  }
}
