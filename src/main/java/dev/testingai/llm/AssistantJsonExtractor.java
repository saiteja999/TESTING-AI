package dev.testingai.llm;

/** Strips optional markdown code fences small local models sometimes emit. */
public final class AssistantJsonExtractor {

  private AssistantJsonExtractor() {}

  /**
   * If the model wrapped reasoning around the payload, pull the first top-level JSON array substring.
   */
  public static String extractFirstJsonArray(String raw) {
    if (raw == null) {
      return "";
    }
    int start = raw.indexOf('[');
    if (start < 0) {
      return raw.trim();
    }
    int depth = 0;
    boolean inString = false;
    boolean escape = false;
    for (int i = start; i < raw.length(); i++) {
      char ch = raw.charAt(i);
      if (escape) {
        escape = false;
        continue;
      }
      if (ch == '\\' && inString) {
        escape = true;
        continue;
      }
      if (ch == '"') {
        inString = !inString;
        continue;
      }
      if (inString) {
        continue;
      }
      if (ch == '[') {
        depth++;
      } else if (ch == ']') {
        depth--;
        if (depth == 0) {
          return raw.substring(start, i + 1);
        }
      }
    }
    return raw.trim();
  }

  public static String stripMarkdownFences(String raw) {
    if (raw == null) {
      return "";
    }
    String s = raw.trim();
    if (!s.startsWith("```")) {
      return s;
    }
    int firstLineBreak = s.indexOf('\n');
    if (firstLineBreak == -1) {
      return s;
    }
    s = s.substring(firstLineBreak + 1);
    int fence = s.lastIndexOf("```");
    if (fence != -1) {
      s = s.substring(0, fence);
    }
    return s.trim();
  }
}
