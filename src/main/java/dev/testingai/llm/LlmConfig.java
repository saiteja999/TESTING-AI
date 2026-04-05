package dev.testingai.llm;

import java.net.URI;
import java.util.Objects;

/** POC: reads LM Studio / OpenAI-compatible settings from environment variables. */
public final class LlmConfig {

  public static final String ENV_BASE_URL = "LLM_BASE_URL";
  public static final String ENV_MODEL = "LLM_MODEL";
  public static final String ENV_API_KEY = "LLM_API_KEY";
  public static final String ENV_MAX_TOKENS = "LLM_MAX_TOKENS";

  /** Default completion cap; raise for many elements or models that use reasoning tokens. */
  public static final int DEFAULT_MAX_TOKENS = 8192;

  /**
   * Default LM Studio server origin (no path). OpenAI-compatible calls use {@code /v1/chat/completions}
   * under this host — see {@link #normalizeOpenAiBaseUrl(String)}.
   */
  public static final String DEFAULT_LM_STUDIO_ORIGIN = "http://127.0.0.1:1234";

  private final String baseUrl;
  private final String model;
  private final String apiKey;
  private final int maxTokens;

  public LlmConfig(String baseUrl, String model, String apiKey) {
    this(baseUrl, model, apiKey, DEFAULT_MAX_TOKENS);
  }

  public LlmConfig(String baseUrl, String model, String apiKey, int maxTokens) {
    this.baseUrl =
        normalizeOpenAiBaseUrl(trimTrailingSlash(Objects.requireNonNull(baseUrl, "baseUrl")));
    this.model = Objects.requireNonNull(model, "model");
    this.apiKey = apiKey == null ? "" : apiKey;
    this.maxTokens = maxTokens > 0 ? maxTokens : DEFAULT_MAX_TOKENS;
  }

  /**
   * Ensures the URL points at an OpenAI-compatible API root ending in {@code /v1}. LM Studio is
   * reachable at {@code http://127.0.0.1:1234}; chat completions live at {@code .../v1/chat/completions}.
   */
  public static String normalizeOpenAiBaseUrl(String url) {
    String u = trimTrailingSlash(url.trim());
    try {
      URI uri = URI.create(u);
      String path = uri.getPath();
      if (path == null || path.isEmpty() || path.equals("/")) {
        return u + "/v1";
      }
    } catch (IllegalArgumentException ignored) {
      // keep u
    }
    if (!u.endsWith("/v1")) {
      return u + "/v1";
    }
    return u;
  }

  public static LlmConfig fromEnv() {
    String base =
        firstNonBlank(
            System.getenv(ENV_BASE_URL),
            DEFAULT_LM_STUDIO_ORIGIN);
    String model = firstNonBlank(System.getenv(ENV_MODEL), "qwen/qwen3-4b");
    String key = System.getenv(ENV_API_KEY);
    if (key == null) {
      key = "";
    }
    int maxTok = DEFAULT_MAX_TOKENS;
    String mt = System.getenv(ENV_MAX_TOKENS);
    if (mt != null && !mt.isBlank()) {
      try {
        maxTok = Integer.parseInt(mt.trim());
      } catch (NumberFormatException ignored) {
        maxTok = DEFAULT_MAX_TOKENS;
      }
    }
    return new LlmConfig(base, model, key, maxTok);
  }

  private static String firstNonBlank(String value, String defaultValue) {
    if (value == null || value.isBlank()) {
      return defaultValue;
    }
    return value.trim();
  }

  private static String trimTrailingSlash(String url) {
    if (url.endsWith("/")) {
      return url.substring(0, url.length() - 1);
    }
    return url;
  }

  public String chatCompletionsEndpoint() {
    return baseUrl + "/chat/completions";
  }

  public String baseUrl() {
    return baseUrl;
  }

  public String model() {
    return model;
  }

  public String apiKey() {
    return apiKey;
  }

  public boolean hasApiKey() {
    return !apiKey.isBlank();
  }

  public int maxTokens() {
    return maxTokens;
  }
}
