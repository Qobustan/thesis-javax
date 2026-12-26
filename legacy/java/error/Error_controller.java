package de.hhu.javax.gameofadvistors.error;

import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @deprecated This controller is part of the old architecture. For new code, use:
 *     de.hhu.javax.gameofadvistors.adapter.in.web.ErrorController
 */
@Deprecated(forRemoval = true)
// @RestController - Disabled to prevent ambiguous mapping with ErrorController
public final class Error_controller {

  @RequestMapping(path = "/error_known")
  public String known_error() {
    return "Hierbei handelt es sich um einen bekannten Fehler. Falls Sie der Systemadministrator sind, "
        + "setzen Sie bitte die entsprechende Einstellung in der Zeile 'server.error.whitelabel.enabled'"
        + " in error_pages.properties auf 'false', um mehr darüber zu erfahren.";
  }

  @RequestMapping(path = "/error_unknown")
  public String unexpectable_error() {
    return "Unerwarteter Zustand eintreten; der Dienst ist vorübergehend blockiert!";
  }

  @RequestMapping(path = "/error_dos_ddos_overload")
  public String dos_ddos_overload_error() {
    return "System überlastet! Daher ist der Dienst ist vorübergehend blockiert!";
  }

  @RequestMapping(path = "/not_registered")
  public String not_registered() {
    return "Sie sind noch nicht registriert, bitte wenden Sie sich mit Ihrer GitHub-ID beim Administrator!";
  }
}
