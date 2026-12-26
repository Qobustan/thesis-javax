package de.hhu.javax.gameofadvistors.authentification.login;

import de.hhu.javax.gameofadvistors.application.service.UserRolesApplicationService;
import de.hhu.javax.gameofadvistors.general_annotations_production.External;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import java.io.Serial;
import java.io.Serializable;
import java.util.Collection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;

/**
 * @deprecated This service has been moved to
 *     de.hhu.javax.gameofadvistors.application.service.UserRolesApplicationService This class now
 *     delegates to the new application service for backwards compatibility.
 */
@Deprecated
@Service
@SemiDocumented
public class UserRolesManagerService implements Serializable {

  @Serial private static final long serialVersionUID = 3_484_350_494_162_704_925L;

  @External
  public static @NotNull String finalCheckIfUnknown(
      @NotNull Collection<? extends GrantedAuthority> authorities) {
    return UserRolesApplicationService.finalCheckIfUnknown(authorities);
  }

  @External
  public static @Nullable String checkIfAdminIfFirstLogin(
      @NotNull Collection<? extends GrantedAuthority> authorities) {
    return UserRolesApplicationService.checkIfAdminIfFirstLogin(authorities);
  }

  @External
  public static @Nullable String checkIfProfessorIfFirstLogin(
      @NotNull Collection<? extends GrantedAuthority> authorities) {
    return UserRolesApplicationService.checkIfProfessorIfFirstLogin(authorities);
  }

  @Nullable
  public static String checkIfStudentIfFirstLogin(
      @NotNull Collection<? extends GrantedAuthority> authorities) {
    return UserRolesApplicationService.checkIfStudentIfFirstLogin(authorities);
  }
}
