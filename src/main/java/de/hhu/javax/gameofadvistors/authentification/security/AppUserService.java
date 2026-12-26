package de.hhu.javax.gameofadvistors.authentification.security;

import de.hhu.javax.gameofadvistors.application.service.AdministratorApplicationService;
import de.hhu.javax.gameofadvistors.application.service.ProfessorApplicationService;
import de.hhu.javax.gameofadvistors.application.service.StudentApplicationService;
import de.hhu.javax.gameofadvistors.domain.model.professor.Professor;
import de.hhu.javax.gameofadvistors.domain.model.student.Student;
import de.hhu.javax.gameofadvistors.general_annotations_production.ProductiveExample;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import jakarta.validation.constraints.NotNull;
import java.io.Serial;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import org.jboss.logging.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Component;

@Component
@Scope("prototype")
public class AppUserService
    implements OAuth2UserService<OAuth2UserRequest, OAuth2User>, Serializable {

  private static final Logger LOGGER = Logger.getLogger(AppUserService.class.getName());

  private static boolean logIsWanted = false;

  private final DefaultOAuth2UserService defaultService = new DefaultOAuth2UserService();

  private ManagedAuthorities roleOfUser;

  private final StudentApplicationService studentApplicationService;

  private final ProfessorApplicationService professorApplicationService;

  boolean newAdminPrepareProperties = false;

  private final AdministratorApplicationService administratorApplicationService;

  @Serial private static final long serialVersionUID;

  static {
    serialVersionUID = 3_484_350_493_162_704_965L;
  }

  @NotNull
  public AppUserService(
      @Autowired AdministratorApplicationService administratorApplicationService,
      @Autowired StudentApplicationService studentApplicationService,
      @Autowired ProfessorApplicationService professorApplicationService) {
    this.administratorApplicationService = administratorApplicationService;
    this.studentApplicationService = studentApplicationService;
    this.professorApplicationService = professorApplicationService;
  }

  @LazyResource
  @NotNull
  public boolean isNewAdminPrepareProperties() {
    return newAdminPrepareProperties;
  }

  @LazyResource
  @NotNull
  public void setNewAdminPrepareProperties(boolean newAdminPrepareProperties) {
    this.newAdminPrepareProperties = newAdminPrepareProperties;
  }

  @LazyResource
  @NotNull
  public static boolean isLogIsWanted() {
    return logIsWanted;
  }

  @LazyResource
  @NotNull
  public static void setLogIsWanted(boolean logIsWanted) {
    AppUserService.logIsWanted = logIsWanted;
  }

  @LazyResource
  @NotNull
  public DefaultOAuth2UserService getDefaultService() {
    return defaultService;
  }

  @LazyResource
  @NotNull
  public ManagedAuthorities getRoleOfUser() {
    return roleOfUser;
  }

  @LazyResource
  @NotNull
  private void setRoleOfUser(ManagedAuthorities roleOfUser) {
    this.roleOfUser = roleOfUser;
  }

  @LazyResource
  @NotNull
  public static String mapStringToProperties(long key, String mapString) {
    String prefix = "administrator. admins." + key + ".";
    StringBuilder sb = new StringBuilder();

    // Klammern entfernen
    mapString = mapString.trim();
    if (mapString.startsWith("{")) mapString = mapString.substring(1);
    if (mapString.endsWith("}")) mapString = mapString.substring(0, mapString.length() - 1);

    String[] entries = mapString.split(", ? =[a-zA-Z0-9_]+=");

    for (String entry : entries) {
      String[] kv = entry.split("=", 2);
      if (kv.length != 2) continue;

      String rawKey = kv[0].trim();
      String value = kv[1].trim();

      if (value.equals("null") || value.isEmpty()) continue;

      String camelKey = toCamelCase(rawKey);

      sb.append(prefix).append(camelKey).append("=").append(value).append("\n");
    }

    return sb.toString();
  }

  @LazyResource
  @NotNull
  private static String toCamelCase(String s) {
    StringBuilder result = new StringBuilder();
    boolean upper = false;

    for (char c : s.toCharArray()) {
      if (c == '_') {
        upper = true;
      } else {
        result.append(upper ? Character.toUpperCase(c) : c);
        upper = false;
      }
    }

    return result.toString();
  }

  @LazyResource
  @NotNull
  @Override
  public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
    OAuth2User originalUser = defaultService.loadUser(userRequest);
    if (newAdminPrepareProperties) {
      System.out.println(
          "Wichtig: Die Nummer kann variieren, diese Ausgabe bitte in die"
              + " administrator_config.properties - Datei einfügen, um den neuen Administrator hinzuzufügen");
      System.out.println(mapStringToProperties(2L, originalUser.getAttributes().toString()));
    }
    if (logIsWanted) {
      LOGGER.info("originalUser = " + originalUser);
    }
    Set<GrantedAuthority> authorities = new HashSet<>(originalUser.getAuthorities());
    switch (getRole(originalUser)) {
      case ROLE_STUDENT:
        {
          authorities.add(new SimpleGrantedAuthority("ROLE_STUDENT"));
          setRoleOfUser(ManagedAuthorities.ROLE_STUDENT);
          break;
        }
      case ROLE_PROFESSOR:
        {
          authorities.add(new SimpleGrantedAuthority("ROLE_PROFESSOR"));
          setRoleOfUser(ManagedAuthorities.ROLE_PROFESSOR);
          break;
        }
      case ROLE_ADMIN:
        {
          authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN"));
          setRoleOfUser(ManagedAuthorities.ROLE_ADMIN);
          break;
        }
      default:
        {
          authorities.add(new SimpleGrantedAuthority("ROLE_UNKNOWN"));
          setRoleOfUser(ManagedAuthorities.ROLE_UNKNOWN);
          break;
        }
    }
    return new DefaultOAuth2User(authorities, originalUser.getAttributes(), "id");
  }

  @LazyResource
  @NotNull
  @ProductiveExample
  private ManagedAuthorities getRole(OAuth2User originalUser) {
    String visitorLogin = originalUser.getAttribute("login");
    Long visitorId = getLongAttribute(originalUser);

    // 1. Prüfe ob Administrator (via Aggregat aus Properties)
    if (isAdministrator(visitorLogin, visitorId)) {
      return ManagedAuthorities.ROLE_ADMIN;
    }

    // 2. Prüfe ob Professor (aus DB)
    if (isProfessor(visitorLogin, visitorId)) {
      return ManagedAuthorities.ROLE_PROFESSOR;
    }

    // 3. Prüfe ob Studenten (aus DB)
    Optional<Student> student = studentApplicationService.loadStudent(visitorId);
    if (student.isPresent()) {
      return ManagedAuthorities.ROLE_STUDENT;
    }

    // 4. Neuer Benutzer – wird bei der Registrierung angelegt
    return ManagedAuthorities.ROLE_STUDENT;
  }

  /**
   * Prüft, ob der Benutzer ein Administrator ist. Wer in der Administrator-Liste steht, ist
   * Administrator (siehe Projektbeschreibung). Ein Benutzer ist nur dann Administrator, wenn SOWOHL
   * Login ALS AUCH ID übereinstimmen.
   */
  private boolean isAdministrator(String login, Long id) {
    if (administratorApplicationService == null || administratorApplicationService.isEmpty()) {
      return false;
    }

    if (login == null || id == null) {
      return false;
    }

    // Prüfe ob Login existiert und ob die ID zum selben Administrator gehört
    return administratorApplicationService
        .findByLogin(login)
        .map(admin -> java.util.Objects.equals(admin.getId(), id))
        .orElse(false);
  }

  /**
   * Prüft, ob der Benutzer ein Professor ist. Wer in der Datenbank als Professor gespeichert ist,
   * ist Professor.
   */
  private boolean isProfessor(String login, Long id) {
    if (id == null) {
      return false;
    }

    Optional<Professor> professor = professorApplicationService.loadProfessor(id);
    return professor.isPresent();
  }

  /**
   * Legacy method that automatically created a new student in the database for unknown users.
   * Registration is now handled explicitly via the registration page.
   *
   * @deprecated Use the registration page flow instead.
   */
  @Deprecated(forRemoval = true)
  @SuppressWarnings("unused")
  private void autoCreateStudentForUnknownUser(
      OAuth2User originalUser, String visitorLogin, Long visitorId) {
    String name = originalUser.getAttribute("name");
    String firstName = "Student";
    String lastName = visitorLogin != null ? visitorLogin : "Unknown";

    if (name != null && !name.trim().isEmpty()) {
      String[] nameParts = name.trim().split("\\s+", 2);
      firstName = nameParts[0];
      if (nameParts.length > 1) {
        lastName = nameParts[1];
      }
    }

    studentApplicationService.createStudent(firstName, lastName);
    LOGGER.info(
        "Neuer Student automatisch erstellt: "
            + firstName
            + " "
            + lastName
            + " (ID: "
            + visitorId
            + ")");
  }

  private Long getLongAttribute(OAuth2User user) {
    Object value = user.getAttribute("id");
    switch (value) {
      case null -> {
        return null;
      }
      case Long l -> {
        return l;
      }
      case Integer i -> {
        return i.longValue();
      }
      case String s -> {
        try {
          return Long.parseLong(s);
        } catch (NumberFormatException e) {
          return null;
        }
      }
      default -> {}
    }
    return null;
  }
}
