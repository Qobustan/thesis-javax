package de.hhu.javax.gameofadvistors.jsoup_html_tests.presence_loader_resources;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import de.hhu.javax.gameofadvistors.shared_resources.annotations.LazyResource;
import de.hhu.javax.gameofadvistors.shared_resources.annotations.SemiDocumented;
import de.hhu.javax.gameofadvistors.test_annotations.ContextBootClassesConfigurator;
import java.io.UnsupportedEncodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.util.StringUtils;

@TestConfiguration
@Scope("prototype")
@SemiDocumented
@ContextBootClassesConfigurator
@Component
public class FrontendPageDocumentGenerator {

  private final ObjectProvider<MockMvc> mockMvcProvider;
  private final Charset preferredCharset;

  // Default UTF-8
  public FrontendPageDocumentGenerator(ObjectProvider<MockMvc> mockMvcProvider) {
    this(mockMvcProvider, "UTF-8");
  }

  // Alternatives Encoding; bspw. UTF-16
  public FrontendPageDocumentGenerator(
      ObjectProvider<MockMvc> mockMvcProvider, String preferredEncoding) {
    this.mockMvcProvider = mockMvcProvider;
    // Cache the Charset instance for better performance
    this.preferredCharset =
        StringUtils.hasText(preferredEncoding)
            ? Charset.forName(preferredEncoding)
            : StandardCharsets.UTF_8;
  }

  public Document getParsedDocument(String path) throws Exception {
    MockMvc mockMvc = mockMvcProvider.getIfAvailable();
    if (mockMvc == null) {
      throw new UnsupportedEncodingException("MockMvc not available");
    }

    MvcResult pageContent = mockMvc.perform(get(path)).andReturn();
    String pageHtml = pageContent.getResponse().getContentAsString(preferredCharset);
    return Jsoup.parse(pageHtml);
  }

  @LazyResource
  public ObjectProvider<MockMvc> getMockMvcProvider() {
    return mockMvcProvider;
  }

  @LazyResource
  public String getPreferredEncoding() {
    return preferredCharset.name();
  }
}
