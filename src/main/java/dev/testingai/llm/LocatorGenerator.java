package dev.testingai.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import dev.testingai.model.ElementLocatorResult;
import dev.testingai.model.ExtractedElement;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class LocatorGenerator {

  private static final String SYSTEM_PROMPT_RESOURCE = "/prompts/locator-system.txt";

  private final ObjectMapper objectMapper;
  private final ChatCompletionsClient client;
  private final String systemPrompt;

  public LocatorGenerator(ObjectMapper objectMapper, LlmConfig config) {
    this(objectMapper, new ChatCompletionsClient(config, objectMapper));
  }

  public LocatorGenerator(ObjectMapper objectMapper, ChatCompletionsClient client) {
    this.objectMapper = Objects.requireNonNull(objectMapper, "objectMapper");
    this.client = Objects.requireNonNull(client, "client");
    this.systemPrompt = loadSystemPrompt();
  }

  private static String loadSystemPrompt() {
    try (InputStream in = LocatorGenerator.class.getResourceAsStream(SYSTEM_PROMPT_RESOURCE)) {
      if (in == null) {
        throw new IllegalStateException("Missing " + SYSTEM_PROMPT_RESOURCE);
      }
      return new String(in.readAllBytes(), StandardCharsets.UTF_8);
    } catch (IOException e) {
      throw new IllegalStateException("Could not read " + SYSTEM_PROMPT_RESOURCE, e);
    }
  }

  /**
   * Sends a batch of extracted elements to the LLM and expects a JSON array of locator results.
   */
  public List<ElementLocatorResult> generate(List<ExtractedElement> elements)
      throws IOException, InterruptedException {
    Objects.requireNonNull(elements, "elements");
    if (elements.isEmpty()) {
      return List.of();
    }

    String userPayload = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(elements);
    String userMessage =
        "Here is a JSON array of UI elements from the current page. "
            + "Return ONLY a JSON array (no markdown, no commentary) with one object per input element, "
            + "same order and same count as the input.\n"
            + "Schema example for ONE element (your reply must be an array of such objects):\n"
            + "[{\"element\":\"Username\",\"locators\":{\"primary\":\"//input[@name='user']\","
            + "\"secondary\":\"//label[normalize-space()='User']/following::input[1]\","
            + "\"primaryCss\":\"input[name=user]\",\"secondaryCss\":\"\"},\"confidence\":0.85}]\n\n"
            + "Separate array elements with commas. Each object must end with }}, before the next {. "
            + "Put confidence next to locators, never inside locators.\n\n"
            + "Input elements JSON:\n"
            + userPayload;

    String assistantRaw = client.complete(systemPrompt, userMessage);
    String json = AssistantJsonExtractor.stripMarkdownFences(assistantRaw);
    json = AssistantJsonExtractor.extractFirstJsonArray(json);
    json = LocatorJsonRepair.insertCommasBetweenAdjacentObjects(json);
    try {
      JsonNode root = objectMapper.readTree(json);
      if (!root.isArray()) {
        throw new IOException("Expected JSON array, got: " + root.getNodeType());
      }
      ArrayNode arr = (ArrayNode) root;
      LocatorJsonRepair.hoistConfidenceOutOfLocators(arr);
      List<ElementLocatorResult> out = new ArrayList<>(arr.size());
      for (JsonNode n : arr) {
        out.add(objectMapper.treeToValue(n, ElementLocatorResult.class));
      }
      return out;
    } catch (IOException e) {
      throw new IOException(
          "Could not parse locator JSON from model. Raw content:\n" + assistantRaw, e);
    }
  }
}
