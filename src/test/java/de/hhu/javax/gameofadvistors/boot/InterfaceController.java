package de.hhu.javax.gameofadvistors.boot;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.UnmappedController;
import jdk.jfr.Experimental;
import org.springframework.web.bind.annotation.GetMapping;

@ToBeClarified
@Legacy(forRemoval = false)
@Experimental
@UnmappedController
@SuppressWarnings("unused")
interface InterfaceController {
  @GetMapping("/iface")
  void ifaceMethod();
}
