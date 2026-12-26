package de.hhu.javax.gameofadvistors.jsoup_html_tests.presence_loader_resources;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import de.hhu.javax.gameofadvistors.test_annotations.ContextBootClassesConfigurator;
import org.jsoup.nodes.Document;
import org.junit.jupiter.api.TestInstance;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Scope;
import org.springframework.test.web.servlet.MockMvc;

@Import({FrontendPageDocumentGenerator.class})
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@SemiDocumented
@Scope("prototype")
@ContextBootClassesConfigurator
public class LoginRegisterFrontendPresenceLoader {

  /*
   * Deaktiviere falsche IDE - Warnungen...
   */
  @SuppressWarnings("all")
  @Autowired
  protected MockMvc mockMvc;

  public Document getFrontendPageDocument(String path) throws Exception {
    return getFrontendPageDocument(path, "UTF-8");
  }

  public Document getFrontendPageDocument(String path, String encoding) throws Exception {
    FrontendPageDocumentGenerator generator =
        new FrontendPageDocumentGenerator(getMockMvcProvider(), encoding);
    return generator.getParsedDocument(path);
  }

  private ObjectProvider<MockMvc> getMockMvcProvider() {
    return new ObjectProvider<>() {
      @Override
      public MockMvc getIfAvailable() {
        return mockMvc;
      }
    };
  }
}
