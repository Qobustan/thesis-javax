package de.hhu.javax.gameofadvistors.authentification.security.security_config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import de.hhu.javax.gameofadvistors.config.SecurityConfig;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

public class SecurityConfigSystemOutTest {

  // Speichert System.out für Restore
  private PrintStream originalOut;
  private ByteArrayOutputStream outContent;

  @BeforeEach
  void setUpStreams() {
    originalOut = System.out;
    outContent = new ByteArrayOutputStream();
    System.setOut(new PrintStream(outContent));
  }

  @AfterEach
  void restoreStreams() {
    System.setOut(originalOut);
  }

  // Subklasse mit spezifischen Rückgabewerten
  static class StdOutSecurityConfig extends SecurityConfig {
    @Override
    protected boolean isOutputOfRegisteredEndpointsIsWanted() {
      return false;
    }

    @Override
    protected boolean isOutputOfRegisteredEndpointsIsWantedAsLogger() {
      return false;
    }

    @Override
    protected boolean isOutputOfRegisteredEndpointsIsWantedAsStandardOutput() {
      return true;
    }
  }

  @Test
  void testLogEndpointsSystemOut() throws Exception {
    // Arrange
    StdOutSecurityConfig config = new StdOutSecurityConfig();
    RequestMappingHandlerMapping handlerMapping = mock(RequestMappingHandlerMapping.class);

    // Dummy HandlerMethod
    HandlerMethod handlerMethod = mock(HandlerMethod.class);

    // RequestMappingInfo als Schlüssel statt Object
    RequestMappingInfo requestMappingInfo = RequestMappingInfo.paths("/dummy").build();
    Map<RequestMappingInfo, HandlerMethod> dummyHandlerMethods =
        Collections.singletonMap(requestMappingInfo, handlerMethod);
    when(handlerMapping.getHandlerMethods()).thenReturn(dummyHandlerMethods);

    // Act
    CommandLineRunner runner = config.logEndpoints(handlerMapping);
    assertNotNull(runner, "CommandLineRunner must not be null.");

    runner.run();

    // Assert Output
    String output = outContent.toString();
    assertTrue(output.contains("=== Registrierte Endpoints ==="), "Header-Ausgabe fehlt");
    // Suche nach Mapping-Key "/dummy"
    assertTrue(output.contains("/dummy"), "RequestMappingInfo-Key fehlt in der Ausgabe");
    assertTrue(output.contains("->"), "Zuordnung Mapping->Handler fehlt");
    assertTrue(output.contains("=============================="), "Footer-Ausgabe fehlt");

    // Überprüfen, dass getHandlerMethods() beim Mapping aufgerufen wurde
    verify(handlerMapping).getHandlerMethods();
  }
}
