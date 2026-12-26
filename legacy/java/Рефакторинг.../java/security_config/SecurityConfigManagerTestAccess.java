package de.hhu.javax.gameofadvistors.authentification.security.security_config;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @deprecated This class has been moved to
 *     de.hhu.javax.gameofadvistors.config.SecurityConfigManagerTestAccess
 */
@Deprecated
public class SecurityConfigManagerTestAccess extends SecurityConfigManager {

  private static final Logger LOGGER =
      Logger.getLogger(de.hhu.javax.gameofadvistors.config.SecurityConfig.class.getName());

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
