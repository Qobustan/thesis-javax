package de.hhu.javax.gameofadvistors.adapter.in.web.login;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Web adapter for error handling. Part of the Onion Architecture's adapter layer. */
@RestController
public class ErrorController {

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

  @RequestMapping(path = "not_registered")
  public String not_registered() {
    return "Sie sind noch nicht registriert, bitte wenden Sie sich mit Ihrer GitHub-ID beim Administrator!";
  }
}
