package de.hhu.javax.gameofadvistors.general_annotations_production;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/*
 * This annotation indicates that a method is to be considered as an external resource; it shall only serve to its
 * owner and may not be used in its class; usually it is considered to be part of a service (sea parte de un service).
 */

@Target({ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.SOURCE)
@SemiDocumented
public @interface External {}
