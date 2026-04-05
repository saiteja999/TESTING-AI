package dev.testingai.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ExtractedElement {

  private String tag = "";
  private String componentType = "";
  private String label = "";
  private String textSnippet = "";
  private String fieldsetLegend = "";
  private ElementAttributes attributes = new ElementAttributes();

  public String getTag() {
    return tag;
  }

  public void setTag(String tag) {
    this.tag = tag == null ? "" : tag;
  }

  public String getComponentType() {
    return componentType;
  }

  public void setComponentType(String componentType) {
    this.componentType = componentType == null ? "" : componentType;
  }

  public String getLabel() {
    return label;
  }

  public void setLabel(String label) {
    this.label = label == null ? "" : label;
  }

  public String getTextSnippet() {
    return textSnippet;
  }

  public void setTextSnippet(String textSnippet) {
    this.textSnippet = textSnippet == null ? "" : textSnippet;
  }

  public String getFieldsetLegend() {
    return fieldsetLegend;
  }

  public void setFieldsetLegend(String fieldsetLegend) {
    this.fieldsetLegend = fieldsetLegend == null ? "" : fieldsetLegend;
  }

  public ElementAttributes getAttributes() {
    return attributes;
  }

  public void setAttributes(ElementAttributes attributes) {
    this.attributes = attributes != null ? attributes : new ElementAttributes();
  }
}
