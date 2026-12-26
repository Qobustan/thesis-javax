package de.hhu.javax.gameofadvistors.general_annotations_production;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.ElementType.METHOD;
import static java.lang.annotation.ElementType.TYPE;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import java.lang.annotation.Documented;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({FIELD, TYPE, METHOD})
@Retention(RetentionPolicy.SOURCE)
@Documented
@LazyResource
public @interface MayBeNull {
  boolean permanent() default false;

  boolean forRemoval() default true;
}
