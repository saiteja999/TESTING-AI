package dev.testingai.extract;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

/** Ensures the bundled script stays targeted (no universal selector). */
class PageElementExtractorScriptTest {

  @Test
  void scriptDoesNotUseUniversalSelector() throws Exception {
    String script;
    try (InputStream in = getClass().getResourceAsStream("/extract-page-elements.js")) {
      assertTrue(in != null, "extract-page-elements.js must be on test classpath");
      script = new String(in.readAllBytes(), StandardCharsets.UTF_8);
    }
    assertFalse(
        script.contains("querySelectorAll('*')"),
        "Avoid querySelectorAll('*'); use targeted selectors only");
    assertTrue(script.contains("querySelectorAll(selector)"));
    assertTrue(script.contains("select_control"), "SELECT should map to select_control");
    assertTrue(script.contains("text_area"), "TEXTAREA should map to text_area");
  }
}
