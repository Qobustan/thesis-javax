package de.hhu.javax.gameofadvistors.authentification.logger;

import de.hhu.javax.gameofadvistors.authentification.security.ManagedAuthorities;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class LoginHistoryLogger {

  public static boolean checkIfFirstLogin(ManagedAuthorities role) {
    // TODO Hier würde später in der Datenbank abgefragt werden...
    switch (role) {
      case ROLE_STUDENT -> {
        Logger.getAnonymousLogger()
            .log(Level.INFO, "Anfrage, ob der Studenten schonmal hier war...");
        return true;
      }
      case ROLE_ADMIN -> {
        Logger.getAnonymousLogger()
            .log(Level.INFO, "Anfrage, ob der Administrator schonmal hier war...");
        return true;
      }
      case ROLE_PROFESSOR -> {
        Logger.getAnonymousLogger()
            .log(Level.INFO, "Anfrage, ob der Professor schonmal hier war...");
        return true;
      }
      default -> {
        Logger.getAnonymousLogger().warning("Unknown role");
        return false;
      }
    }
  }
}
