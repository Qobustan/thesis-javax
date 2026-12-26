package de.hhu.javax.gameofadvistors.test_annotations;

import de.hhu.javax.gameofadvistors.boot.GameOfAdvistorsApplication;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Every test which is supposed to test elements on the frontend via WebMvcTest has to be annotated
 * with FrontendTests to work correctly like intended.
 */
@SpringBootTest(classes = GameOfAdvistorsApplication.class)
@AutoConfigureMockMvc
@SemiDocumented
@ActiveProfiles("test")
public @interface FrontendTests {}
