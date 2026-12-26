package de.hhu.javax.gameofadvistors.adapter.in.web;

import java.util.logging.Logger;
import org.springframework.security.access.annotation.Secured;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Web adapter for Unknown user pages. Part of the Onion Architecture's adapter layer. */
@Controller
public class UnknownController {
  @GetMapping("/profiles/profilseite_unknown")
  @Secured("ROLE_UNKNOWN")
  public String profiles_profilseite_unknown() {
    Logger.getAnonymousLogger().warning("Unknown role");
    return "redirect:/error_unknown";
  }
}
