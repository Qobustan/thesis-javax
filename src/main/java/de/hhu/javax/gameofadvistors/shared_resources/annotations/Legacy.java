package de.hhu.javax.gameofadvistors.shared_resources.annotations;

import java.lang.annotation.*;

@SemiDocumented
@Retention(RetentionPolicy.RUNTIME)
@Target({
  ElementType.CONSTRUCTOR,
  ElementType.FIELD,
  ElementType.LOCAL_VARIABLE,
  ElementType.METHOD,
  ElementType.PACKAGE,
  ElementType.MODULE,
  ElementType.PARAMETER,
  ElementType.TYPE
})

/*
 * This annotation shall be used for code which is deprecated; but the default value forRemoval is true because the
 * developers should explicitly declare that they want to keep that lecacy code for development purposes; but not in
 * the main productive system.
 */

public @interface Legacy {
  /**
   * Returns the version in which the annotated element became deprecated. The version string is in
   * the same format and namespace as the value of the {@code @since} javadoc tag. The default value
   * is the empty string.
   *
   * @return the version string
   * @since 9
   */
  @Deprecated
  String since() default "";

  /**
   * Indicates whether the annotated element is subject to removal in a future version. The default
   * value is {@code false}.
   *
   * @return whether the element is subject to removal
   * @since 9
   */
  boolean forRemoval() default true;
}
