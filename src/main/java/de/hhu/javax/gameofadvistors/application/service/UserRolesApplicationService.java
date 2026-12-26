package de.hhu.javax.gameofadvistors.application.service;

import de.hhu.javax.gameofadvistors.general_annotations_production.External;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import java.util.logging.Logger;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

/**
 * Application service for user roles and login management in the Onion Architecture. This service
 * handles role checking and first login logic.
 */
@Service
@SemiDocumented
public class UserRolesApplicationService implements Serializable {

  @Serial private static final long serialVersionUID;

  private static final boolean IGNORE_FIRST_LOGIN;

  static {
    serialVersionUID = 3_484_350_494_162_704_925L;
    IGNORE_FIRST_LOGIN = true;
  }

  private static final Logger LOGGER =
      Logger.getLogger(UserRolesApplicationService.class.getName());

  @External
  public static @NotNull String finalCheckIfUnknown(
      @NotNull Collection<? extends GrantedAuthority> authorities) {
    boolean isUnknown = authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_UNKNOWN"));
    if (isUnknown) {
      Logger.getAnonymousLogger().warning("Unknown role");
    }
    return "redirect:/not_registered";
  }

  @External
  public static @Nullable String checkIfAdminIfFirstLogin(
      @NotNull Collection<? extends GrantedAuthority> authorities) {
    boolean isAdmin = authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    if (isAdmin) {
      if (IGNORE_FIRST_LOGIN) {
        return "forward:/profiles/profilseite_admin";
      }
      // TODO: Re-enable first login check when needed
      // if (LoginHistoryLogger.checkIfFirstLogin(ManagedAuthorities.ROLE_ADMIN)) {
      //   LOGGER.log(Level.INFO, "Ein neuer Administrator hat sich erstmals im System
      // angemeldet!");
      //   return "forward:/registrierung/registrierung_administrator";
      // } else {
      return "forward:/profiles/profilseite_admin";
      // }
    }
    return null;
  }

  @External
  public static @Nullable String checkIfProfessorIfFirstLogin(
      @NotNull Collection<? extends GrantedAuthority> authorities) {
    boolean isProfessor =
        authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_PROFESSOR"));
    if (isProfessor) {
      if (IGNORE_FIRST_LOGIN) {
        return "forward:/profiles/profilseite_professor";
      }
      // TODO: Re-enable first login check when needed
      // if (LoginHistoryLogger.checkIfFirstLogin(ManagedAuthorities.ROLE_PROFESSOR)) {
      //   return "forward:/registrierung/registrierung_professor";
      // } else {
      return "forward:/profiles/profilseite_professor";
      // }
    }
    return null;
  }

  @Nullable
  public static String checkIfStudentIfFirstLogin(
      @NotNull Collection<? extends GrantedAuthority> authorities) {
    boolean isStudent = authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"));
    if (isStudent) {
      if (IGNORE_FIRST_LOGIN) {
        return "forward:/profiles/profilseite_student";
      }
      // TODO: Re-enable first login check when needed
      // if (LoginHistoryLogger.checkIfFirstLogin(ManagedAuthorities.ROLE_STUDENT)) {
      //   return "forward:/registrierung/registrierung_student";
      // } else {
      return "forward:/profiles/profilseite_student";
      // }
    }
    return null;
  }
}
