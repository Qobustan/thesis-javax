package de.hhu.javax.gameofadvistors.general_annotations_production;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
 * For IDE is an annotation which shall be used for parameters which are not necessary for the application itself;
 * but necessary to get rid of false-IDE errors.
 */
@SemiDocumented
@Retention(RetentionPolicy.SOURCE)
@Target({ElementType.PARAMETER, ElementType.TYPE})
public @interface ForIDE {

  /*
   * This shall be used if the block is permanent and not going to get removed.
   */
  boolean permanent() default false;

  /*
   * This shall be reserved for the future and may not be used now.
   * (If the annotation shall be used to suppress like @SuppressWarnings or anything else.
   */
  @Deprecated
  boolean suppressed() default false;

  boolean onlyForThat() default true;
}
