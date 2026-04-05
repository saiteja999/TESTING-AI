package dev.testingai.llm;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AssistantJsonExtractorTest {

  @Test
  void stripsOpeningFenceWithJsonLabel() {
    String raw =
        """
        ```json
        [{"element":"x"}]
        ```
        """;
    assertEquals("[{\"element\":\"x\"}]", AssistantJsonExtractor.stripMarkdownFences(raw));
  }

  @Test
  void leavesPlainJsonUntouched() {
    assertEquals("[1]", AssistantJsonExtractor.stripMarkdownFences("[1]"));
  }

  @Test
  void extractsArrayFromSurroundingText() {
    String raw = "Here you go [{\"a\":1}] thanks";
    assertEquals("[{\"a\":1}]", AssistantJsonExtractor.extractFirstJsonArray(raw));
  }
}
