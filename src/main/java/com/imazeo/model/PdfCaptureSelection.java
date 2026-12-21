package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Viewport, page, element or clip settings for web PDFs. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PdfCaptureSelection {
  private Double scale;
  private String mode;
  private Integer width;
  private Integer height;
  private String selector;
  private Integer clipX;
  private Integer clipY;
  private Integer clipWidth;
  private Integer clipHeight;
  private Boolean javascriptEnabled;
  private Boolean blockTrackers;
  private Boolean autoScroll;
  private Boolean freezeAnimations;
  private Boolean omitBackground;
  private String colorScheme;
  private Boolean reducedMotion;
  private String waitUntil;
  private Integer waitMs;

  public Double getScale() { return scale; }
  public PdfCaptureSelection setScale(Double value) {
    this.scale = value;
    return this;
  }

  public String getMode() { return mode; }
  public PdfCaptureSelection setMode(String value) {
    this.mode = value;
    return this;
  }

  public Integer getWidth() { return width; }
  public PdfCaptureSelection setWidth(Integer value) {
    this.width = value;
    return this;
  }

  public Integer getHeight() { return height; }
  public PdfCaptureSelection setHeight(Integer value) {
    this.height = value;
    return this;
  }

  public String getSelector() { return selector; }
  public PdfCaptureSelection setSelector(String value) {
    this.selector = value;
    return this;
  }

  public Integer getClipX() { return clipX; }
  public PdfCaptureSelection setClipX(Integer value) {
    this.clipX = value;
    return this;
  }

  public Integer getClipY() { return clipY; }
  public PdfCaptureSelection setClipY(Integer value) {
    this.clipY = value;
    return this;
  }

  public Integer getClipWidth() { return clipWidth; }
  public PdfCaptureSelection setClipWidth(Integer value) {
    this.clipWidth = value;
    return this;
  }

  public Integer getClipHeight() { return clipHeight; }
  public PdfCaptureSelection setClipHeight(Integer value) {
    this.clipHeight = value;
    return this;
  }

  public Boolean getJavascriptEnabled() { return javascriptEnabled; }
  public PdfCaptureSelection setJavascriptEnabled(Boolean value) {
    this.javascriptEnabled = value;
    return this;
  }

  public Boolean getBlockTrackers() { return blockTrackers; }
  public PdfCaptureSelection setBlockTrackers(Boolean value) {
    this.blockTrackers = value;
    return this;
  }

  public Boolean getAutoScroll() { return autoScroll; }
  public PdfCaptureSelection setAutoScroll(Boolean value) {
    this.autoScroll = value;
    return this;
  }

  public Boolean getFreezeAnimations() { return freezeAnimations; }
  public PdfCaptureSelection setFreezeAnimations(Boolean value) {
    this.freezeAnimations = value;
    return this;
  }

  public Boolean getOmitBackground() { return omitBackground; }
  public PdfCaptureSelection setOmitBackground(Boolean value) {
    this.omitBackground = value;
    return this;
  }

  public String getColorScheme() { return colorScheme; }
  public PdfCaptureSelection setColorScheme(String value) {
    this.colorScheme = value;
    return this;
  }

  public Boolean getReducedMotion() { return reducedMotion; }
  public PdfCaptureSelection setReducedMotion(Boolean value) {
    this.reducedMotion = value;
    return this;
  }

  public String getWaitUntil() { return waitUntil; }
  public PdfCaptureSelection setWaitUntil(String value) {
    this.waitUntil = value;
    return this;
  }

  public Integer getWaitMs() { return waitMs; }
  public PdfCaptureSelection setWaitMs(Integer value) {
    this.waitMs = value;
    return this;
  }
}
