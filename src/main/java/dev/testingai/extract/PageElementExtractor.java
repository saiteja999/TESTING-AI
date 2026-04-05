package dev.testingai.extract;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.testingai.model.ExtractedElement;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;

/**
 * Runs a single in-page script (targeted selectors only — not {@code querySelectorAll('*')}) and
 * maps the JSON payload to {@link ExtractedElement} instances.
 */
public final class PageElementExtractor {

  private static final String RESOURCE = "/extract-page-elements.js";

  private final ObjectMapper objectMapper;
  private final String script;

  public PageElementExtractor() {
    this(new ObjectMapper());
  }

  public PageElementExtractor(ObjectMapper objectMapper) {
    this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
    this.script = loadScript();
  }

  private static String loadScript() {
    try (InputStream in = PageElementExtractor.class.getResourceAsStream(RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException("Missing classpath resource: " + RESOURCE);
      }
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException("Could not read " + RESOURCE, e);
    }
  }

  /**
   * Executes the extract script in the current browser document and deserializes the result.
   *
   * @return ordered list of interactive candidates (deduplicated in script)
   */
  public List<ExtractedElement> extract(WebDriver driver) {
    Objects.requireNonNull(driver, "driver");
    if (!(driver instanceof JavascriptExecutor js)) {
      throw new IllegalArgumentException("WebDriver must implement JavascriptExecutor");
    }
    Object raw = js.executeScript("return " + script + ";");
    if (!(raw instanceof String json)) {
      throw new IllegalStateException(
          "Expected JSON string from extract script, got: "
              + (raw == null ? "null" : raw.getClass().getName()));
    }
    try {
      return objectMapper.readValue(json, new TypeReference<List<ExtractedElement>>() {});
    } catch (IOException e) {
      throw new IllegalStateException("Failed to parse extract JSON", e);
    }
  }
}
