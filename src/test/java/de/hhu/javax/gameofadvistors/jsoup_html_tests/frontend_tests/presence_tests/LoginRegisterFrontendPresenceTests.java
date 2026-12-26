package de.hhu.javax.gameofadvistors.jsoup_html_tests.frontend_tests.presence_tests;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import de.hhu.javax.gameofadvistors.jsoup_html_tests.presence_loader_resources.LoginRegisterFrontendPresenceLoader;
import de.hhu.javax.gameofadvistors.test_annotations.FrontendTests;
import de.hhu.javax.gameofadvistors.test_annotations.LegacyTest;
import de.hhu.javax.gameofadvistors.test_annotations.ReservedForFuture;
import de.hhu.javax.gameofadvistors.test_annotations.example.Example;
import de.hhu.javax.gameofadvistors.test_annotations.example.ExampleClass;
import org.jsoup.nodes.Document;

@ExampleClass
@FrontendTests
@SuppressWarnings("all")
@ReservedForFuture
public final class LoginRegisterFrontendPresenceTests extends LoginRegisterFrontendPresenceLoader {

  @Example
  @LegacyTest
  void testPresenceOfIndexPageWithDefaultEncoding() throws Exception {
    Document doc = super.getFrontendPageDocument("/");
    assertThat(doc.html()).contains("<html");
  }

  @Example
  @LegacyTest
  void testPresenceOfIndexPageWithUTF16Encoding() throws Exception {
    Document doc = getFrontendPageDocument("/", "UTF-16");
    assertThat(doc.html()).contains("<html");
  }

  @Example
  @LegacyTest
  void testPresenceOfLoginPageWithDefaultEncoding() throws Exception {
    Document doc = getFrontendPageDocument("/login");
    assertThat(doc.html()).contains("<html");
  }

  @Example
  @LegacyTest
  void testPresenceOfLoginPageWithUTF16Encoding() throws Exception {
    Document doc = getFrontendPageDocument("/login", "UTF-16");
    assertThat(doc.html()).contains("<html");
  }
}
