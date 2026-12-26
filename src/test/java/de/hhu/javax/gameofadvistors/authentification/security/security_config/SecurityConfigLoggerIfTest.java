package de.hhu.javax.gameofadvistors.authentification.security.security_config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;

import de.hhu.javax.gameofadvistors.config.SecurityConfig;
import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

public class SecurityConfigLoggerIfTest {

  // Subklasse: Nur dieses if greift!
  static class LoggerIfSecurityConfig extends SecurityConfig {
    @Override
    protected boolean isOutputOfRegisteredEndpointsIsWanted() {
      return true;
    }

    @Override
    protected boolean isOutputOfRegisteredEndpointsIsWantedAsLogger() {
      return false;
    }

    @Override
    protected boolean isOutputOfRegisteredEndpointsIsWantedAsStandardOutput() {
      return false;
    }
  }

  @Test
  void testLogEndpointsLoggerIfBranch() throws Exception {
    LoggerIfSecurityConfig config = new LoggerIfSecurityConfig();
    RequestMappingHandlerMapping handlerMapping = mock(RequestMappingHandlerMapping.class);

    // Test: Nur das erste if wird betreten!
    CommandLineRunner runner = config.logEndpoints(handlerMapping);
    assertNotNull(runner, "CommandLineRunner must not be null.");
    runner.run();
  }
}
