package de.hhu.javax.gameofadvistors.shared_resources.annotations;

import java.lang.annotation.*;

/**
 * SemiDocumented is an annotation which implies that a class or a method which uses it is not
 * documented in the official public documentation in sense of the annotation @Documented; but it
 * only uses annotations which are annotated and an internal documentation for developers may
 * exist...
 */
@Target({ElementType.TYPE, ElementType.PACKAGE, ElementType.METHOD})
@Retention(RetentionPolicy.CLASS)
@Documented
public @interface SemiDocumented {}
