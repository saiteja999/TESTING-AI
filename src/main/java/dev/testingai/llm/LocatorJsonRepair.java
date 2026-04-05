package dev.testingai.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * Local models often omit commas between array elements ({@code ...}{...}}) or nest {@code confidence}
 * inside {@code locators}. These helpers improve parse success for POC runs.
 */
public final class LocatorJsonRepair {

  private LocatorJsonRepair() {}

  /** Inserts missing commas between adjacent objects: {@code ...}{...} → {@code ...},{...}. */
  public static String insertCommasBetweenAdjacentObjects(String json) {
    if (json == null || json.isEmpty()) {
      return json;
    }
    return json.replaceAll("(\\})(\\s*)(\\{)", "$1,$2$3");
  }

  /**
   * If {@code confidence} was wrongly placed inside {@code locators}, move it to the parent element
   * object (Jackson ignores it in {@code locators}, but fixing keeps output consistent).
   */
  public static void hoistConfidenceOutOfLocators(ArrayNode arr) {
    for (JsonNode n : arr) {
      if (!n.isObject()) {
        continue;
      }
      ObjectNode o = (ObjectNode) n;
      JsonNode loc = o.get("locators");
      if (loc != null && loc.isObject()) {
        ObjectNode lo = (ObjectNode) loc;
        if (lo.has("confidence") && !o.has("confidence")) {
          o.set("confidence", lo.remove("confidence"));
        }
      }
    }
  }
}
