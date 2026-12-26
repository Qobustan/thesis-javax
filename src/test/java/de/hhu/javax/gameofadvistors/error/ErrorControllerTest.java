package de.hhu.javax.gameofadvistors.error;

import static org.assertj.core.api.Assertions.assertThat;

import de.hhu.javax.gameofadvistors.adapter.in.web.login.ErrorController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ErrorControllerTest {

  @Test
  @DisplayName("Es existiert ein @ResponseBody, dass bei bekannten Fehlern reagiert")
  public void known_error_test() {
    ErrorController controller = new ErrorController();
    String responseBody = controller.known_error();
    assertThat(responseBody).isNotNull();
    assertThat(responseBody).contains("bekannten Fehler");
  }

  @Test
  @DisplayName("Es existiert ein @ResponseBody, dass bei unerwarteten Fehlern reagiert")
  public void unexpectable_error_test() {
    ErrorController controller = new ErrorController();
    String responseBody = controller.unexpectable_error();
    assertThat(responseBody).isNotNull();
    assertThat(responseBody).contains("Unerwarteter Zustand").contains("vorübergehend blockiert");
  }

  @Test
  @DisplayName("Es existiert ein @ResponseBody, dass bei DOS- und DDOS-Angriffen reagiert")
  public void dos_ddos_overload_error_test() {
    ErrorController controller = new ErrorController();
    String responseBody = controller.dos_ddos_overload_error();
    assertThat(responseBody).isNotNull();
    assertThat(responseBody).contains("System überlastet!").contains("vorübergehend blockiert");
  }
}
