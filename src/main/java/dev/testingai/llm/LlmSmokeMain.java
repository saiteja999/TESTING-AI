package dev.testingai.llm;

import com.fasterxml.jackson.databind.ObjectMapper;

/** Quick check: JVM HttpClient → LM Studio (no Selenium). */
public final class LlmSmokeMain {

  public static void main(String[] args) throws Exception {
    LlmConfig cfg = LlmConfig.fromEnv();
    System.err.println("POST " + cfg.chatCompletionsEndpoint());
    var client = new ChatCompletionsClient(cfg, new ObjectMapper());
    String out =
        client.complete(
            "Reply with exactly the characters: OK",
            "No JSON. Just the two letters OK.");
    System.err.println("assistant: " + out);
  }
}
