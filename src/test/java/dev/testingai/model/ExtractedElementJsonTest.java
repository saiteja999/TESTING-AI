package dev.testingai.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import org.junit.jupiter.api.Test;

class ExtractedElementJsonTest {

  @Test
  void deserializesPayloadMatchingExtractScriptShape() throws Exception {
    String json =
        """
        [
          {
            "tag": "INPUT",
            "componentType": "input_field",
            "label": "Username",
            "textSnippet": "Enter username",
            "fieldsetLegend": "",
            "attributes": {
              "id": "",
              "name": "username",
              "className": "form-control",
              "type": "text",
              "placeholder": "Enter username",
              "role": "",
              "href": "",
              "ariaLabel": "",
              "title": ""
            }
          },
          {
            "tag": "SELECT",
            "componentType": "select_control",
            "label": "Country",
            "textSnippet": "",
            "fieldsetLegend": "Address",
            "attributes": {
              "id": "country",
              "name": "country",
              "className": "",
              "type": "",
              "placeholder": "",
              "role": "",
              "href": "",
              "ariaLabel": "",
              "title": ""
            }
          }
        ]
        """;

    List<ExtractedElement> list =
        new ObjectMapper().readValue(json, new TypeReference<List<ExtractedElement>>() {});

    assertEquals(2, list.size());
    ExtractedElement first = list.get(0);
    assertEquals("INPUT", first.getTag());
    assertEquals("input_field", first.getComponentType());
    assertEquals("Username", first.getLabel());
    assertNotNull(first.getAttributes());
    assertEquals("username", first.getAttributes().getName());

    ExtractedElement second = list.get(1);
    assertEquals("select_control", second.getComponentType());
    assertEquals("Address", second.getFieldsetLegend());
  }
}
