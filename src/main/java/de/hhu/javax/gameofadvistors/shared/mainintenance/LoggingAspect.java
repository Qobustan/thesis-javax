package de.hhu.javax.gameofadvistors.shared.mainintenance;

import de.hhu.javax.gameofadvistors.boot.GameOfAdvistorsApplication;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

  private static final String APP_PACKAGE = "de.hhu.javax.gameofadvistors";

  private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);
  private static final DateTimeFormatter TF = DateTimeFormatter.ISO_INSTANT;

  // Pointcut: alle Methoden im App-Package (ersetze 'de.meinprojekt' durch dein Root-Package)
  @Pointcut("execution(* " + "de.hhu.javax.gameofadvistors" + "..*(..))")
  private void inAppPackage() {}

  // Ausschlüsse: Spring internals, Servlet API und gängige Container/Server, sowie dieses
  // Tracing-Package
  // Aktualisierte Excludes: nur Framework-Pakete und das Aspect-Package selbst ausschließen
  @Pointcut(
      "!within(org.springframework..*) && !within(jakarta.servlet..*) && !within(javax.servlet..*) "
          + "&& !within(org.apache.catalina..*) && !within(org.apache.tomcat..*) && !within(org.eclipse.jetty..*) "
          + "&& !within(io.undertow..*) && !within(org.jboss..*) && !within(org.apache.coyote..*) "
          + "&& !within(com.sun.net.httpserver..*) "
          // exclude the package (or concrete class) where the Aspect lives (verhindert self-match)
          + "&& !within(de.hhu.javax.gameofadvistors.shared.mainintenance..*)")
  private void excludeFrameworkAndContainers() {}

  @Around("inAppPackage() && excludeFrameworkAndContainers()")
  public Object around(ProceedingJoinPoint pjp) throws Throwable {
    // Check if logging is enabled
    if (!GameOfAdvistorsApplication.LOGGER_OUTPUT_IS_WANTED) {
      return pjp.proceed();
    }

    long threadId = Thread.currentThread().getId();
    String ts = TF.format(Instant.now());

    MethodSignature sig = (MethodSignature) pjp.getSignature();
    String className = sig.getDeclaringTypeName();
    String methodName = sig.getName();

    int depth = DEPTH.get();
    String indent = " ".repeat(Math.max(0, depth * 2));

    System.out.printf("%s TID=%d %sCALL %s.%s()%n", ts, threadId, indent, className, methodName);

    DEPTH.set(depth + 1);

    try {
      Object result = pjp.proceed();
      depth = Math.max(0, DEPTH.get() - 1);
      DEPTH.set(depth);
      indent = " ".repeat(Math.max(0, depth * 2));
      System.out.printf(
          "%s TID=%d %sRETURN %s.%s() -> %s%n",
          TF.format(Instant.now()), threadId, indent, className, methodName, safeToString(result));
      return result;
    } catch (Throwable t) {
      depth = Math.max(0, DEPTH.get() - 1);
      DEPTH.set(depth);
      indent = " ".repeat(Math.max(0, depth * 2));
      System.out.printf(
          "%s TID=%d %sEXC %s.%s() : %s%n",
          TF.format(Instant.now()), threadId, indent, className, methodName, t);
      throw t;
    }
  }

  private String safeToString(Object o) {
    try {
      return String.valueOf(o);
    } catch (Throwable t) {
      return "<unprintable>";
    }
  }
}
