package de.hhu.javax.gameofadvistors.test_annotations.display_name;

import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;

import java.lang.annotation.Documented;
import java.lang.annotation.Repeatable;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.apiguardian.api.API;

@Target({TYPE, METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
@API(status = API.Status.STABLE, since = "5.0")
@Repeatable(DisplayNames.class)
public @interface DisplayNameRepeatable {
  String value();
}
