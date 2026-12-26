package de.hhu.javax.gameofadvistors.authentification.security;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import de.hhu.javax.gameofadvistors.authentification.security.security_config.SecurityConfigManagerTestAccess;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

@Deprecated(forRemoval = true)
class SecurityConfigManagerTest {

  // Minimal subclass to instantiate abstract sealed class
  static class TestSecurityConfigManager extends SecurityConfigManagerTestAccess {}

  private TestSecurityConfigManager manager;

  @BeforeEach
  void setUp() {
    manager = new TestSecurityConfigManager();
  }

  @Test
  void testInitialOutputOfRegisteredEndpointsIsWanted() {
    assertFalse(
        manager.getIsOutputOfRegisteredEndpointsIsWanted(),
        "Initial value of outputOfRegisteredEndpointsIsWanted should be false");
  }

  @Test
  void testRequestOutputSetterChangesFlag() {
    // Set true
    manager.getRequestOutputSetter(true);
    assertTrue(
        manager.getIsOutputOfRegisteredEndpointsIsWanted(),
        "After setting to true, isOutputOfRegisteredEndpointsIsWanted should be true");

    // Set false
    manager.getRequestOutputSetter(false);
    assertFalse(
        manager.getIsOutputOfRegisteredEndpointsIsWanted(),
        "After setting to false, isOutputOfRegisteredEndpointsIsWanted should be false");
  }

  @Test
  void testInitialOutputOfRegisteredEndpointsIsWantedAsStandardOutput() {
    assertFalse(
        manager.getIsOutputOfRegisteredEndpointsIsWantedAsStandardOutput(),
        "Initial value of outputOfRegisteredEndpointsIsWantedAsStandardOutput should be false");
  }

  @Test
  void testSetOutputOfRegisteredEndpointsIsWantedAsStandardOutput() {
    manager.getSetOutputOfRegisteredEndpointsIsWantedAsStandardOutput(true);
    assertTrue(
        manager.getIsOutputOfRegisteredEndpointsIsWantedAsStandardOutput(),
        "After setting to true, isOutputOfRegisteredEndpointsIsWantedAsStandardOutput should be true");

    manager.getSetOutputOfRegisteredEndpointsIsWantedAsStandardOutput(false);
    assertFalse(
        manager.getIsOutputOfRegisteredEndpointsIsWantedAsStandardOutput(),
        "After setting to false, isOutputOfRegisteredEndpointsIsWantedAsStandardOutput should be false");
  }

  @Test
  void testInitialOutputOfRegisteredEndpointsIsWantedAsLogger() {
    assertFalse(
        manager.getIsOutputOfRegisteredEndpointsIsWantedAsLogger(),
        "Initial value of outputOfRegisteredEndpointsIsWantedAsLogger should be false");
  }

  @Test
  void testSetOutputOfRegisteredEndpointsIsWantedAsLogger() {
    manager.getSetOutputOfRegisteredEndpointsIsWantedAsLogger(true);
    assertTrue(
        manager.getIsOutputOfRegisteredEndpointsIsWantedAsLogger(),
        "After setting to true, isOutputOfRegisteredEndpointsIsWantedAsLogger should be true");

    manager.getSetOutputOfRegisteredEndpointsIsWantedAsLogger(false);
    assertFalse(
        manager.getIsOutputOfRegisteredEndpointsIsWantedAsLogger(),
        "After setting to false, isOutputOfRegisteredEndpointsIsWantedAsLogger should be false");
  }
}
