package de.hhu.javax.gameofadvistors.test_annotations;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.apiguardian.api.API;

@Target({ElementType.ANNOTATION_TYPE, ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@SemiDocumented
@API(status = API.Status.STABLE, since = "5.0")
/*
 * Legacy...
 */
@SuppressWarnings("all")
public @interface LegacyTest {}
