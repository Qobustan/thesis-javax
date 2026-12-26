package de.hhu.javax.gameofadvistors.shared_resources.annotations.arch_unit_annotations;

import de.hhu.javax.gameofadvistors.general_annotations_production.ForIDE;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SemiDocumented
@ForIDE(permanent = true, onlyForThat = false)
public @interface AggregateMemberObjectInterface {
  boolean forArchUnit() default false;
}
