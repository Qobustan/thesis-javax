package de.hhu.javax.gameofadvistors.user_roles.administrator;

import java.util.HashMap;
import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/** Class is too problematic and with Administratoren redundant... */
@Deprecated(forRemoval = true)
@Component
@ConfigurationProperties(prefix = "administrator")
public class AlleAdministratorenDeprecated {

  private final Map<String, Administrator> administratoren = new HashMap<>();

  public void setAdministratoren(Map<String, AdministratorView> administratoren) {
    this.administratoren.clear();
    if (administratoren != null) {
      this.administratoren.putAll(administratoren);
    }
  }

  public Map<String, AdministratorView> getAdministratoren() {
    return Map.copyOf(administratoren);
  }

  public void add(AdministratorView admin) {
    if (admin != null && admin.getLogin() != null) {
      administratoren.put(admin.getLogin(), admin);
    }
  }

  public boolean remove(String login) {
    return administratoren.remove(login) != null;
  }
}
