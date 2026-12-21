package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** HTML and optional CSS to render as an image. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class HtmlCaptureInput {
  private String html;
  private String css;
  private Double scale;
  private String format;
  private Integer quality;
  private String mode;
  private Integer width;
  private Integer height;
  private String selector;
  private Integer clipX;
  private Integer clipY;
  private Integer clipWidth;
  private Integer clipHeight;
  private Boolean freezeAnimations;
  private Boolean omitBackground;
  private String colorScheme;
  private Boolean reducedMotion;

  public String getHtml() { return html; }
  public HtmlCaptureInput setHtml(String value) {
    this.html = value;
    return this;
  }

  public String getCss() { return css; }
  public HtmlCaptureInput setCss(String value) {
    this.css = value;
    return this;
  }

  public Double getScale() { return scale; }
  public HtmlCaptureInput setScale(Double value) {
    this.scale = value;
    return this;
  }

  public String getFormat() { return format; }
  public HtmlCaptureInput setFormat(String value) {
    this.format = value;
    return this;
  }

  public Integer getQuality() { return quality; }
  public HtmlCaptureInput setQuality(Integer value) {
    this.quality = value;
    return this;
  }

  public String getMode() { return mode; }
  public HtmlCaptureInput setMode(String value) {
    this.mode = value;
    return this;
  }

  public Integer getWidth() { return width; }
  public HtmlCaptureInput setWidth(Integer value) {
    this.width = value;
    return this;
  }

  public Integer getHeight() { return height; }
  public HtmlCaptureInput setHeight(Integer value) {
    this.height = value;
    return this;
  }

  public String getSelector() { return selector; }
  public HtmlCaptureInput setSelector(String value) {
    this.selector = value;
    return this;
  }

  public Integer getClipX() { return clipX; }
  public HtmlCaptureInput setClipX(Integer value) {
    this.clipX = value;
    return this;
  }

  public Integer getClipY() { return clipY; }
  public HtmlCaptureInput setClipY(Integer value) {
    this.clipY = value;
    return this;
  }

  public Integer getClipWidth() { return clipWidth; }
  public HtmlCaptureInput setClipWidth(Integer value) {
    this.clipWidth = value;
    return this;
  }

  public Integer getClipHeight() { return clipHeight; }
  public HtmlCaptureInput setClipHeight(Integer value) {
    this.clipHeight = value;
    return this;
  }

  public Boolean getFreezeAnimations() { return freezeAnimations; }
  public HtmlCaptureInput setFreezeAnimations(Boolean value) {
    this.freezeAnimations = value;
    return this;
  }

  public Boolean getOmitBackground() { return omitBackground; }
  public HtmlCaptureInput setOmitBackground(Boolean value) {
    this.omitBackground = value;
    return this;
  }

  public String getColorScheme() { return colorScheme; }
  public HtmlCaptureInput setColorScheme(String value) {
    this.colorScheme = value;
    return this;
  }

  public Boolean getReducedMotion() { return reducedMotion; }
  public HtmlCaptureInput setReducedMotion(Boolean value) {
    this.reducedMotion = value;
    return this;
  }
}
