package de.hhu.javax.gameofadvistors.test_annotations;

import de.hhu.javax.gameofadvistors.boot.GameOfAdvistorsApplication;
import de.hhu.javax.gameofadvistors.boot.ServletInitializer;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.springframework.test.context.ContextConfiguration;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SemiDocumented
@ContextConfiguration(classes = {GameOfAdvistorsApplication.class, ServletInitializer.class})
public @interface ContextBootClassesConfigurator {}
