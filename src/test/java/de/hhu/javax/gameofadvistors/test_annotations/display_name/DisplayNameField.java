package de.hhu.javax.gameofadvistors.test_annotations.display_name;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.apiguardian.api.API;

@Target({ElementType.FIELD, ElementType.TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@SemiDocumented
@API(status = API.Status.STABLE, since = "1.0")
public @interface DisplayNameField {
  String value() default "null";
}
