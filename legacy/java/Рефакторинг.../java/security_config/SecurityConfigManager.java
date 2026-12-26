package de.hhu.javax.gameofadvistors.authentification.security.security_config;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @deprecated This class has been moved to
 *     de.hhu.javax.gameofadvistors.config.SecurityConfigManager
 */
@Deprecated
public class SecurityConfigManager {

  private static final Logger LOGGER =
      Logger.getLogger(de.hhu.javax.gameofadvistors.config.SecurityConfig.class.getName());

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
