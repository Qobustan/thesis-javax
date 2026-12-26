package de.hhu.javax.gameofadvistors.boot;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.UnmappedController;
import jdk.jfr.Experimental;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@ToBeClarified
@Legacy(forRemoval = false)
@Experimental
@UnmappedController
public class NoValueMappingControllers {
  @RequestMapping
  public static class NoValueMappingController {
    @GetMapping("/nv")
    public void foo() {}
  }
}
