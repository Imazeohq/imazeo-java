package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

/** Public URL and browser settings for PDF rendering. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class WebsitePdfInput {
  @JsonUnwrapped
  private PdfLayout layout;
  private PdfCaptureSelection capture;
  private Double scale;
  private String cssMedia;
  private Boolean printBackground;
  private String url;
  private String device;
  private String colorScheme;
  private Boolean javascriptEnabled;

  public PdfLayout getLayout() { return layout; }
  public WebsitePdfInput setLayout(PdfLayout value) {
    this.layout = value;
    return this;
  }

  public PdfCaptureSelection getCapture() { return capture; }
  public WebsitePdfInput setCapture(PdfCaptureSelection value) {
    this.capture = value;
    return this;
  }

  public Double getScale() { return scale; }
  public WebsitePdfInput setScale(Double value) {
    this.scale = value;
    return this;
  }

  public String getCssMedia() { return cssMedia; }
  public WebsitePdfInput setCssMedia(String value) {
    this.cssMedia = value;
    return this;
  }

  public Boolean getPrintBackground() { return printBackground; }
  public WebsitePdfInput setPrintBackground(Boolean value) {
    this.printBackground = value;
    return this;
  }

  public String getUrl() { return url; }
  public WebsitePdfInput setUrl(String value) {
    this.url = value;
    return this;
  }

  public String getDevice() { return device; }
  public WebsitePdfInput setDevice(String value) {
    this.device = value;
    return this;
  }

  public String getColorScheme() { return colorScheme; }
  public WebsitePdfInput setColorScheme(String value) {
    this.colorScheme = value;
    return this;
  }

  public Boolean getJavascriptEnabled() { return javascriptEnabled; }
  public WebsitePdfInput setJavascriptEnabled(Boolean value) {
    this.javascriptEnabled = value;
    return this;
  }
}
