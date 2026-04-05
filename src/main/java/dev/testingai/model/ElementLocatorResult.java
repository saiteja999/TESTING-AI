package dev.testingai.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ElementLocatorResult {

  private String element = "";
  private LocatorStrategies locators = new LocatorStrategies();
  private Double confidence;

  public String getElement() {
    return element;
  }

  public void setElement(String element) {
    this.element = element == null ? "" : element;
  }

  public LocatorStrategies getLocators() {
    return locators;
  }

  public void setLocators(LocatorStrategies locators) {
    this.locators = locators != null ? locators : new LocatorStrategies();
  }

  public Double getConfidence() {
    return confidence;
  }

  public void setConfidence(Double confidence) {
    this.confidence = confidence;
  }
}
