package de.hhu.javax.gameofadvistors.authentification.security;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.hhu.javax.gameofadvistors.boot.GameOfAdvistorsApplication;
import de.hhu.javax.gameofadvistors.test_annotations.display_name.DisplayNameRepeatable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = GameOfAdvistorsApplication.class)
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class AccessSecurityTests {

  @Autowired private MockMvc mockMvc;

  @Test
  @DisplayName("Startseite ist korrekt ohne Authentifizierung erreichbar")
  void testMainPageCallable() throws Exception {
    mockMvc.perform(get("/")).andExpect(status().is2xxSuccessful());
  }

  @Test
  @DisplayNameRepeatable("Studentenprofil ist nicht ohne Authentifizierung erreichbar")
  @DisplayNameRepeatable("Es erfolgt eine Weiterleitung zu OAuth")
  void testNonAuthorizesStudentProfilesRedirectToGithubOAuth() throws Exception {
    mockMvc
        .perform(get("/profiles/profilseite_student"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("http://localhost/oauth2/authorization/github"));
  }

  @Test
  @DisplayNameRepeatable("Professorenprofil ist nicht ohne Authentifizierung erreichbar")
  @DisplayNameRepeatable("Es erfolgt eine Weiterleitung zu OAuth")
  void testNonAuthorizesProfessorProfilesRedirectToGithubOAuth() throws Exception {
    mockMvc
        .perform(get("/profiles/profilseite_professor"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("http://localhost/oauth2/authorization/github"));
  }

  @Test
  @DisplayNameRepeatable("Administratorenprofil ist nicht ohne Authentifizierung erreichbar")
  @DisplayNameRepeatable("Es erfolgt eine Weiterleitung zu OAuth")
  void testNonAuthorizesAdministratorProfilesRedirectToGithubOAuth() throws Exception {
    mockMvc
        .perform(get("/profiles/profilseite_administrator"))
        .andExpect(status().is3xxRedirection())
        .andExpect(redirectedUrl("http://localhost/oauth2/authorization/github"));
  }
}
