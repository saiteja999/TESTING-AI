package dev.testingai.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ElementAttributes {

  private String id = "";
  private String name = "";
  private String className = "";
  private String type = "";
  private String placeholder = "";
  private String role = "";
  private String href = "";
  private String ariaLabel = "";
  private String title = "";

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id == null ? "" : id;
  }

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name == null ? "" : name;
  }

  public String getClassName() {
    return className;
  }

  public void setClassName(String className) {
    this.className = className == null ? "" : className;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type == null ? "" : type;
  }

  public String getPlaceholder() {
    return placeholder;
  }

  public void setPlaceholder(String placeholder) {
    this.placeholder = placeholder == null ? "" : placeholder;
  }

  public String getRole() {
    return role;
  }

  public void setRole(String role) {
    this.role = role == null ? "" : role;
  }

  public String getHref() {
    return href;
  }

  public void setHref(String href) {
    this.href = href == null ? "" : href;
  }

  public String getAriaLabel() {
    return ariaLabel;
  }

  public void setAriaLabel(String ariaLabel) {
    this.ariaLabel = ariaLabel == null ? "" : ariaLabel;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title == null ? "" : title;
  }
}
