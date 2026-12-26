package de.hhu.javax.gameofadvistors.boot.annotations;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jdbc.repository.config.EnableJdbcRepositories;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@SpringBootConfiguration
@EnableAutoConfiguration
@ComponentScan(
    excludeFilters = {
      @org.springframework.context.annotation.ComponentScan.Filter(
          type = org.springframework.context.annotation.FilterType.CUSTOM,
          classes = {org.springframework.boot.context.TypeExcludeFilter.class}),
      @org.springframework.context.annotation.ComponentScan.Filter(
          type = org.springframework.context.annotation.FilterType.CUSTOM,
          classes = {org.springframework.boot.autoconfigure.AutoConfigurationExcludeFilter.class})
    })
@SpringBootApplication(
    scanBasePackages = {
      "de.hhu.javax.gameofadvistors",
      "de.hhu.javax.gameofadvistors.authentification.security"
    })
@ComponentScan("de.hhu.javax.gameofadvistors")
@EnableJdbcRepositories(basePackages = "de.hhu.javax.gameofadvistors.adapter.out.persistence")
public @interface SpringBootApplicationDictionary {
  boolean otherSpringBootApplicationExists() default true;
}
