package de.hhu.javax.gameofadvistors.config;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Test access helper for security configuration. Part of the Onion Architecture's configuration
 * layer.
 */
public non-sealed class SecurityConfigManagerTestAccess extends SecurityConfigManager {

  private static final Logger LOGGER = Logger.getLogger(SecurityConfig.class.getName());

  public boolean getIsOutputOfRegisteredEndpointsIsWanted() {
    return super.isOutputOfRegisteredEndpointsIsWanted();
  }

  @LazyResource
  public void getRequestOutputSetter(boolean request) {
    super.requestOutputSetter(request);
  }

  public boolean getIsOutputOfRegisteredEndpointsIsWantedAsStandardOutput() {
    return super.isOutputOfRegisteredEndpointsIsWantedAsStandardOutput();
  }

  @LazyResource
  public void getSetOutputOfRegisteredEndpointsIsWantedAsStandardOutput(
      boolean outputOfRegisteredEndpointsIsWantedAsStandardOutput) {
    super.setOutputOfRegisteredEndpointsIsWantedAsStandardOutput(
        outputOfRegisteredEndpointsIsWantedAsStandardOutput);
  }

  public boolean getIsOutputOfRegisteredEndpointsIsWantedAsLogger() {
    return super.isOutputOfRegisteredEndpointsIsWantedAsLogger();
  }

  @LazyResource
  public void getSetOutputOfRegisteredEndpointsIsWantedAsLogger(
      boolean outputOfRegisteredEndpointsIsWantedAsLogger) {
    super.setOutputOfRegisteredEndpointsIsWantedAsLogger(
        outputOfRegisteredEndpointsIsWantedAsLogger);
  }

  protected SecurityConfigManagerTestAccess() {
    LOGGER.log(
        Level.FINEST,
        "INTERNAL MESSAGE: An SecurityConfigManagerTestAccess instance has been created!",
        this.getClass().getName());
  }
}
