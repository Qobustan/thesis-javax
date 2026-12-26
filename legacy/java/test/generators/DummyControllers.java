package de.hhu.javax.gameofadvistors.tests.generators;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.Legacy;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.ToBeClarified;
import jdk.jfr.Experimental;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@ToBeClarified
@Deprecated
@Legacy(forRemoval = false)
@Experimental
public class DummyControllers {
  @RequestMapping("/class")
  public static class DummyController {
    @GetMapping("/get")
    public void m1() {}

    @PostMapping("/post")
    public void m2() {}

    @RequestMapping("/req")
    public void m3() {}

    @SuppressWarnings("unused")
    public void mNoAnnotation() {}
  }

  public static class DummySuperController {}

  @SuppressWarnings("unused")
  public static class DummyChildController extends DummySuperController {
    @GetMapping("/child")
    public void childMethod() {}
  }

  public static class NoSuperClassDummyController {
    @org.springframework.web.bind.annotation.GetMapping("/nsc")
    public void foo() {}
  }
}
