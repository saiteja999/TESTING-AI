package dev.testingai.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LocatorStrategies {

  private String primary = "";
  private String secondary = "";
  private String primaryCss = "";
  private String secondaryCss = "";

  public String getPrimary() {
    return primary;
  }

  public void setPrimary(String primary) {
    this.primary = primary == null ? "" : primary;
  }

  public String getSecondary() {
    return secondary;
  }

  public void setSecondary(String secondary) {
    this.secondary = secondary == null ? "" : secondary;
  }

  public String getPrimaryCss() {
    return primaryCss;
  }

  public void setPrimaryCss(String primaryCss) {
    this.primaryCss = primaryCss == null ? "" : primaryCss;
  }

  public String getSecondaryCss() {
    return secondaryCss;
  }

  public void setSecondaryCss(String secondaryCss) {
    this.secondaryCss = secondaryCss == null ? "" : secondaryCss;
  }
}
