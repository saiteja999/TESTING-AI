package dev.testingai.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.testingai.llm.dto.ChatMessage;
import dev.testingai.llm.dto.ChatRequest;
import dev.testingai.llm.dto.ChatResponse;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.net.http.HttpClient.Version;
import java.util.List;
import java.util.Objects;

public final class ChatCompletionsClient {

  private static final Duration TIMEOUT = Duration.ofMinutes(6);

  private final LlmConfig config;
  private final ObjectMapper objectMapper;
  private final HttpClient httpClient;

  public ChatCompletionsClient(LlmConfig config, ObjectMapper objectMapper) {
    this(
        config,
        objectMapper,
        HttpClient.newBuilder()
            .version(Version.HTTP_1_1)
            .connectTimeout(TIMEOUT)
            .build());
  }

  public ChatCompletionsClient(LlmConfig config, ObjectMapper objectMapper, HttpClient httpClient) {
    this.config = Objects.requireNonNull(config, "config");
    this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
    this.httpClient = Objects.requireNonNull(httpClient, "httpClient");
  }

  public String complete(String systemPrompt, String userMessage) throws IOException, InterruptedException {
    ChatRequest body = new ChatRequest();
    body.setModel(config.model());
    body.setTemperature(0.2);
    body.setStream(false);
    body.setMaxTokens(config.maxTokens());
    body.setMessages(
        List.of(
            new ChatMessage("system", systemPrompt),
            new ChatMessage("user", userMessage)));

    String json = objectMapper.writeValueAsString(body);
    HttpRequest.Builder rb =
        HttpRequest.newBuilder()
            .uri(URI.create(config.chatCompletionsEndpoint()))
            .timeout(TIMEOUT)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(json));

    if (config.hasApiKey()) {
      rb.header("Authorization", "Bearer " + config.apiKey());
    }

    HttpResponse<String> response = httpClient.send(rb.build(), HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() < 200 || response.statusCode() >= 300) {
      throw new IOException(
          "LLM HTTP " + response.statusCode() + ": " + response.body());
    }

    ChatResponse parsed = objectMapper.readValue(response.body(), ChatResponse.class);
    if (parsed.getChoices() == null || parsed.getChoices().isEmpty()) {
      throw new IOException("LLM response has no choices: " + response.body());
    }
    ChatResponse.Message msg = parsed.getChoices().get(0).getMessage();
    if (msg == null) {
      throw new IOException("LLM response missing message: " + response.body());
    }
    String text = msg.effectiveText();
    if (text == null || text.isBlank()) {
      throw new IOException("LLM response empty content and reasoning: " + response.body());
    }
    return text;
  }
}
