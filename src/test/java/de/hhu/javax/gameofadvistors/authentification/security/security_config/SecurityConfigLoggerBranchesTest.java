package de.hhu.javax.gameofadvistors.authentification.security.security_config;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import de.hhu.javax.gameofadvistors.config.SecurityConfig;
import java.util.Collections;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.CommandLineRunner;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

public class SecurityConfigLoggerBranchesTest {

  // Variante 1: Nur das erste if (Level.FINEST) - wie zuvor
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

  // Variante 2: else if Logger-Level (Level.INFO) + forEach
  static class LoggerElseIfSecurityConfig extends SecurityConfig {
    @Override
    protected boolean isOutputOfRegisteredEndpointsIsWanted() {
      return false;
    }

    @Override
    protected boolean isOutputOfRegisteredEndpointsIsWantedAsLogger() {
      return true;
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

    CommandLineRunner runner = config.logEndpoints(handlerMapping);
    assertNotNull(runner, "CommandLineRunner must not be null.");
    runner.run();
  }

  @Test
  void testLogEndpointsLoggerElseIfBranchWithForEach() throws Exception {
    LoggerElseIfSecurityConfig config = new LoggerElseIfSecurityConfig();
    RequestMappingHandlerMapping handlerMapping = mock(RequestMappingHandlerMapping.class);

    // Dummy für forEach: Ein gültiges Mapping
    HandlerMethod handlerMethod = mock(HandlerMethod.class);
    RequestMappingInfo mappingInfo = RequestMappingInfo.paths("/foo").build();
    Map<RequestMappingInfo, HandlerMethod> dummyMap =
        Collections.singletonMap(mappingInfo, handlerMethod);
    when(handlerMapping.getHandlerMethods()).thenReturn(dummyMap);

    CommandLineRunner runner = config.logEndpoints(handlerMapping);
    assertNotNull(runner, "CommandLineRunner must not be null.");
    runner.run();
  }
}
