package de.hhu.javax.gameofadvistors.test_annotations.example;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.assertj.core.annotation.Beta;
import org.springframework.context.annotation.Lazy;

/**
 * ExampleClass is the analogon for classes; an annotation which implies that it only contains
 * methods, variables or any other source shall be related to resources annotated with @Example for
 * newcoming developers; adn may be helpful regarding additional tests. These tests which are
 * annotated with @Example shall mean that these tests might get dropped; but are examples to show
 * how our test mechanisms work and must be used. So this is a kind of "pseudo-documentation" why
 * that annotation also contains our "SemiDocumented"-annotation. So these tests might get deleted;
 * from a theoretical point of view, but we do not recommend it. Since this may change in the
 * future, we also decided to annotate these tests with "Beta".
 */
@Target(value = {ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.SOURCE)
@SemiDocumented
@Lazy
@Beta
public @interface ExampleClass {}
