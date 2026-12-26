package de.hhu.javax.gameofadvistors.general_annotations_production;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.SOURCE)

/*
 * Indicates that a method is potentially able to produce a bean to be managed by the Spring container; but actually
 * not used in active production.
 */

public @interface InactiveBean {
  /**
   * This provides information about the potential to be used; default is false, which means that
   * this method could be potentially problematic or inherit unsafe in use, so developers may take
   * care; while true indicates safety.
   */
  boolean isUsable() default false;
}
