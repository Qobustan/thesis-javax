package de.hhu.javax.gameofadvistors.shared_resources.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.context.annotation.Lazy;

/**
 * LazyResource is an annotation which implies that a method, variable or any other source shall be
 * used in the near future or for further things like testing, developing et cetera; especially it
 * may not be deleted on a "safe" way.
 */
@Target(value = {ElementType.TYPE_USE, ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.SOURCE)
@SemiDocumented
@Lazy
@SuppressWarnings("unused")
public @interface LazyResource {}
