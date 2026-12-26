package de.hhu.javax.gameofadvistors.boot;

import jakarta.validation.constraints.NotNull;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

public class ServletInitializer extends SpringBootServletInitializer {

  @Override
  @NotNull
  protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
    return application.sources(GameOfAdvistorsApplication.class);
  }
}
