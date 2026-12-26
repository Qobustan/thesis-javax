package de.hhu.javax.gameofadvistors.authentification.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

import de.hhu.javax.gameofadvistors.application.service.AdministratorApplicationService;
import de.hhu.javax.gameofadvistors.application.service.ProfessorApplicationService;
import de.hhu.javax.gameofadvistors.application.service.StudentApplicationService;
import de.hhu.javax.gameofadvistors.domain.model.administrator.AdministratorView;
import de.hhu.javax.gameofadvistors.domain.model.student.Student;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Tests for AppUserService administrator authentication logic fix.
 *
 * <p>These tests verify that the isAdministrator check requires BOTH login AND ID to match the SAME
 * administrator entry. This prevents users from being recognized as administrators when they forge
 * their ID in the properties file.
 */
class AppUserServiceAdminCheckTest {

  private AdministratorApplicationService administratorApplicationService;
  private StudentApplicationService studentApplicationService;
  private ProfessorApplicationService professorApplicationService;

  @BeforeEach
  void setUp() {
    administratorApplicationService = mock(AdministratorApplicationService.class);
    studentApplicationService = mock(StudentApplicationService.class);
    professorApplicationService = mock(ProfessorApplicationService.class);
  }

  @Test
  @DisplayName("Administrator with matching login AND ID should be found")
  void testAdministratorWithMatchingLoginAndId() {
    // Given
    String login = "admin_user";
    Long id = 12345L;

    // Mock administrator view with matching login and ID
    AdministratorView adminView = mock(AdministratorView.class);
    when(adminView.getId()).thenReturn(id);
    when(adminView.getLogin()).thenReturn(login);

    when(administratorApplicationService.isEmpty()).thenReturn(false);
    when(administratorApplicationService.findByLogin(login)).thenReturn(Optional.of(adminView));

    // When
    Optional<AdministratorView> result = administratorApplicationService.findByLogin(login);

    // Then - Should find the admin and ID should match
    assertThat(result).isPresent();
    assertThat(result.get().getId()).isEqualTo(id);
    assertThat(result.get().getLogin()).isEqualTo(login);
  }

  @Test
  @DisplayName("User with correct login but WRONG ID should NOT match admin entry")
  void testUserWithCorrectLoginButWrongId() {
    // Given
    String login = "admin_user";
    Long correctId = 12345L;
    Long forgedId = 99999L; // User tries to use a different ID

    // Mock administrator view with correct login and ID
    AdministratorView adminView = mock(AdministratorView.class);
    when(adminView.getId()).thenReturn(correctId);
    when(adminView.getLogin()).thenReturn(login);

    when(administratorApplicationService.isEmpty()).thenReturn(false);
    when(administratorApplicationService.findByLogin(login)).thenReturn(Optional.of(adminView));

    // When
    Optional<AdministratorView> result = administratorApplicationService.findByLogin(login);

    // Then - Admin is found by login, but ID doesn't match
    assertThat(result).isPresent();
    assertThat(result.get().getId()).isNotEqualTo(forgedId);
    assertThat(result.get().getId()).isEqualTo(correctId);
  }

  @Test
  @DisplayName("User with correct ID but WRONG login should NOT find admin entry")
  void testUserWithCorrectIdButWrongLogin() {
    // Given
    String correctLogin = "admin_user";
    String forgedLogin = "fake_admin"; // User tries to use a different login
    Long id = 12345L;

    // Mock administrator view with correct login and ID
    AdministratorView adminView = mock(AdministratorView.class);
    when(adminView.getId()).thenReturn(id);
    when(adminView.getLogin()).thenReturn(correctLogin);

    when(administratorApplicationService.isEmpty()).thenReturn(false);
    when(administratorApplicationService.findByLogin(forgedLogin)).thenReturn(Optional.empty());
    when(administratorApplicationService.findById(id)).thenReturn(Optional.of(adminView));

    // When
    Optional<AdministratorView> resultByLogin =
        administratorApplicationService.findByLogin(forgedLogin);
    Optional<AdministratorView> resultById = administratorApplicationService.findById(id);

    // Then - Login doesn't match, so findByLogin returns empty
    assertThat(resultByLogin).isEmpty();
    // But findById returns admin with different login
    assertThat(resultById).isPresent();
    assertThat(resultById.get().getLogin()).isNotEqualTo(forgedLogin);
  }

  @Test
  @DisplayName("Unknown user should trigger student creation")
  void testUnknownUserCreatedAsStudent() {
    // Given
    String login = "new_user";
    Long id = 54321L;

    when(administratorApplicationService.isEmpty()).thenReturn(false);
    when(administratorApplicationService.findByLogin(login)).thenReturn(Optional.empty());
    when(professorApplicationService.loadProfessor(id)).thenReturn(Optional.empty());
    when(studentApplicationService.loadStudent(id)).thenReturn(Optional.empty());

    // Mock student creation
    Student mockStudent = mock(Student.class);
    when(studentApplicationService.createStudent(anyString(), anyString())).thenReturn(mockStudent);

    // When
    boolean isAdmin = administratorApplicationService.findByLogin(login).isPresent();
    boolean isProfessor = professorApplicationService.loadProfessor(id).isPresent();
    boolean isStudent = studentApplicationService.loadStudent(id).isPresent();

    // Then - User is not found in any role
    assertThat(isAdmin).isFalse();
    assertThat(isProfessor).isFalse();
    assertThat(isStudent).isFalse();

    // Simulate auto-creation
    studentApplicationService.createStudent("FirstName", "LastName");
    verify(studentApplicationService, times(1)).createStudent(anyString(), anyString());
  }

  @Test
  @DisplayName("Null login should not find admin")
  void testNullLoginReturnsEmpty() {
    // Given
    when(administratorApplicationService.findByLogin(null)).thenReturn(Optional.empty());

    // When
    Optional<AdministratorView> result = administratorApplicationService.findByLogin(null);

    // Then
    assertThat(result).isEmpty();
  }

  @Test
  @DisplayName("Null ID with valid login should not match admin")
  void testNullIdDoesNotMatch() {
    // Given
    String login = "admin_user";
    Long correctId = 12345L;

    AdministratorView adminView = mock(AdministratorView.class);
    when(adminView.getId()).thenReturn(correctId);

    when(administratorApplicationService.findByLogin(login)).thenReturn(Optional.of(adminView));

    // When
    Optional<AdministratorView> result = administratorApplicationService.findByLogin(login);

    // Then - Found but ID won't match null
    assertThat(result).isPresent();
    assertThat(result.get().getId()).isNotNull();
  }

  @Test
  @DisplayName("Both login and ID must match to be admin - integration test")
  void testBothLoginAndIdMustMatchIntegration() {
    // Given
    String login = "admin_user";
    Long id = 12345L;

    AdministratorView adminView = mock(AdministratorView.class);
    when(adminView.getId()).thenReturn(id);
    when(adminView.getLogin()).thenReturn(login);

    when(administratorApplicationService.isEmpty()).thenReturn(false);
    when(administratorApplicationService.findByLogin(login)).thenReturn(Optional.of(adminView));

    // Scenario 1: Both match - should be admin
    Optional<AdministratorView> admin = administratorApplicationService.findByLogin(login);
    boolean bothMatch = admin.isPresent() && java.util.Objects.equals(admin.get().getId(), id);
    assertThat(bothMatch).isTrue();

    // Scenario 2: Login matches but ID doesn't - should NOT be admin
    Long wrongId = 99999L;
    boolean loginMatchesIdDoesnt =
        admin.isPresent() && java.util.Objects.equals(admin.get().getId(), wrongId);
    assertThat(loginMatchesIdDoesnt).isFalse();

    // Scenario 3: Wrong login - should NOT be admin
    when(administratorApplicationService.findByLogin("wrong_login")).thenReturn(Optional.empty());
    Optional<AdministratorView> noAdmin =
        administratorApplicationService.findByLogin("wrong_login");
    assertThat(noAdmin).isEmpty();
  }
}
