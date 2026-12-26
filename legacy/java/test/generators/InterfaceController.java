package de.hhu.javax.gameofadvistors.tests.generators;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import jdk.jfr.Experimental;
import org.springframework.web.bind.annotation.GetMapping;

@ToBeClarified
@Deprecated
@Legacy(forRemoval = false)
@Experimental
interface InterfaceController {
  @GetMapping("/iface")
  void ifaceMethod();
}
