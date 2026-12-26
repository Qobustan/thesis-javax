package de.hhu.javax.gameofadvistors.tests.generators;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import jdk.jfr.Experimental;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@ToBeClarified
@Deprecated
@Legacy(forRemoval = false)
@Experimental
public class NoValueMappingControllers {
  @RequestMapping
  public static class NoValueMappingController {
    @GetMapping("/nv")
    public void foo() {}
  }
}
