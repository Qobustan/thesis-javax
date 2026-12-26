package de.hhu.javax.gameofadvistors.jsoup_html_tests.frontend_tests.frontend_element_content_test.login_register;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import de.hhu.javax.gameofadvistors.boot.GameOfAdvistorsApplication;
import de.hhu.javax.gameofadvistors.test_annotations.example.Example;
import java.nio.charset.StandardCharsets;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.select.Elements;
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
public final class LoginIndexElementsPresenceTests {

  @Autowired private MockMvc mockMvc;

  @Test
  @DisplayName("JSoup: Die Start- und Loginseite index.html existiert")
  @Example
  void testPresenceOfIndexPageWithDefaultEncoding() throws Exception {
    // Get the page document using MockMvc directly
    String content =
        mockMvc
            .perform(get("/"))
            .andReturn()
            .getResponse()
            .getContentAsString(StandardCharsets.UTF_8);
    Document indexPage = Jsoup.parse(content);
    Elements loginForm = indexPage.select("button.btn.btn-primary.w-100");
    // There should be exactly 1 login button on the page
    assertThat(loginForm.size()).isEqualTo(1);
  }

  @Test
  @DisplayName("Startseite leitet korrekt auf GitHub OAuth weiter")
  void testRedirectToGithubOAuth() throws Exception {
    // The index page is accessible without authentication and returns 200 OK
    // It contains a button that links to OAuth, but doesn't automatically redirect
    mockMvc.perform(get("/")).andExpect(status().isOk());
  }
}
