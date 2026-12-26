package de.hhu.javax.gameofadvistors.config;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Base class for security configuration management. Part of the Onion Architecture's configuration
 * layer.
 */
public sealed class SecurityConfigManager permits SecurityConfig, SecurityConfigManagerTestAccess {

  private static final Logger LOGGER = Logger.getLogger(SecurityConfig.class.getName());

  private boolean outputOfRegisteredEndpointsIsWanted = false;
  private boolean outputOfRegisteredEndpointsIsWantedAsStandardOutput = false;
  private boolean outputOfRegisteredEndpointsIsWantedAsLogger = false;

  protected boolean isOutputOfRegisteredEndpointsIsWanted() {
    return outputOfRegisteredEndpointsIsWanted;
  }

  @LazyResource
  protected void requestOutputSetter(boolean request) {
    outputOfRegisteredEndpointsIsWanted = request;
  }

  protected boolean isOutputOfRegisteredEndpointsIsWantedAsStandardOutput() {
    return outputOfRegisteredEndpointsIsWantedAsStandardOutput;
  }

  @LazyResource
  protected void setOutputOfRegisteredEndpointsIsWantedAsStandardOutput(
      boolean outputOfRegisteredEndpointsIsWantedAsStandardOutput) {
    this.outputOfRegisteredEndpointsIsWantedAsStandardOutput =
        outputOfRegisteredEndpointsIsWantedAsStandardOutput;
  }

  protected boolean isOutputOfRegisteredEndpointsIsWantedAsLogger() {
    return outputOfRegisteredEndpointsIsWantedAsLogger;
  }

  @LazyResource
  protected void setOutputOfRegisteredEndpointsIsWantedAsLogger(
      boolean outputOfRegisteredEndpointsIsWantedAsLogger) {
    this.outputOfRegisteredEndpointsIsWantedAsLogger = outputOfRegisteredEndpointsIsWantedAsLogger;
  }

  protected SecurityConfigManager() {
    LOGGER.log(
        Level.FINEST,
        "INTERNAL MESSAGE: An SecurityConfigManager instance has been created!",
        this.getClass().getName());
  }
}
