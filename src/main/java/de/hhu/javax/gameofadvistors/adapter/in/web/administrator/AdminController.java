package de.hhu.javax.gameofadvistors.adapter.in.web.administrator;

import de.hhu.javax.gameofadvistors.application.service.AdministratorApplicationService;
import de.hhu.javax.gameofadvistors.domain.model.administrator.AdministratorView;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyBean;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Web adapter for Administrator profile and registration pages. Part of the Onion Architecture's
 * adapter layer.
 */
@Controller
public class AdminController {

  private static final Logger LOGGER = Logger.getLogger(AdminController.class.getName());

  private final AdministratorApplicationService administratorApplicationService;

  public AdminController(AdministratorApplicationService administratorApplicationService) {
    this.administratorApplicationService = administratorApplicationService;
  }

  @LazyBean
  @Secured("ROLE_ADMIN")
  public AdministratorView findAdministrator(@AuthenticationPrincipal OAuth2User oauthUser) {
    String login = oauthUser.getAttribute("login");

    AdministratorView admin =
        administratorApplicationService
            .findByLogin(login)
            .orElseThrow(
                () -> new IllegalStateException("Administrator nicht gefunden (login): " + login));

    LOGGER.log(Level.INFO, "Administrator gefunden: " + admin);

    return admin;
  }

  @GetMapping("/profiles/profilseite_admin")
  @Secured("ROLE_ADMIN")
  public String profiles_profilseite_admin(
      Model model, @AuthenticationPrincipal OAuth2User oauthUser) {
    String login = oauthUser.getAttribute("login");

    model.addAttribute("admin", login);
    return "profiles/profilseite_admin";
  }

  @GetMapping("/registrierung/registrierung_administrator")
  @Secured("ROLE_ADMIN")
  public String registrierung_seite_admin() {
    return "registrierung/registrierung_administrator";
  }
}
