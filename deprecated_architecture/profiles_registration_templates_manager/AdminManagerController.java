package de.hhu.javax.gameofadvistors.profiles_registration_templates_manager;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyBean;
import de.hhu.javax.gameofadvistors.user_roles.administrator.AdministratorView;
import de.hhu.javax.gameofadvistors.user_roles.administrator.AlleAdministratoren;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * @deprecated This controller is part of the old architecture. For new code, use:
 *     de.hhu.javax.gameofadvistors.adapter.in.web.AdminController (future)
 */
@Deprecated
@Controller
public class AdminManagerController {

  private static final Logger LOGGER = Logger.getLogger(AdminManagerController.class.getName());

  private final AlleAdministratoren alleAdministratoren;

  public AdminManagerController(AlleAdministratoren alleAdministratoren) {
    this.alleAdministratoren = alleAdministratoren;
  }

  @LazyBean
  @Secured("ROLE_ADMIN")
  public AdministratorView findAdministrator(@AuthenticationPrincipal OAuth2User oauthUser) {
    String login = oauthUser.getAttribute("login");

    AdministratorView admin =
        alleAdministratoren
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
