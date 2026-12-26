package de.hhu.javax.gameofadvistors.test_annotations;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@LazyResource
@SemiDocumented
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
@SuppressWarnings("unused")
public @interface ReservedForFuture {
  boolean value() default true;

  boolean enabled() default true;

  boolean enabledByDefault() default true;

  boolean disabled() default false;

  boolean disabledByDefault() default false;
}
