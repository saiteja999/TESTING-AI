package dev.testingai.llm;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class LlmConfigTest {

  @Test
  void appendsV1WhenOriginHasNoPath() {
    assertEquals(
        "http://127.0.0.1:1234/v1",
        LlmConfig.normalizeOpenAiBaseUrl("http://127.0.0.1:1234"));
  }

  @Test
  void leavesV1BaseUnchanged() {
    assertEquals(
        "http://127.0.0.1:1234/v1",
        LlmConfig.normalizeOpenAiBaseUrl("http://127.0.0.1:1234/v1"));
  }

  @Test
  void stripsTrailingSlashBeforeNormalize() {
    var cfg = new LlmConfig("http://127.0.0.1:1234/", "m", "");
    assertEquals("http://127.0.0.1:1234/v1", cfg.baseUrl());
    assertEquals("http://127.0.0.1:1234/v1/chat/completions", cfg.chatCompletionsEndpoint());
  }
}
