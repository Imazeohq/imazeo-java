package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

/** Embedded HTML and CSS to render as a PDF. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class HtmlPdfInput {
  @JsonUnwrapped
  private PdfLayout layout;
  private PdfCaptureSelection capture;
  private String html;
  private String css;
  private Double scale;
  private String cssMedia;
  private Boolean printBackground;

  public PdfLayout getLayout() { return layout; }
  public HtmlPdfInput setLayout(PdfLayout value) {
    this.layout = value;
    return this;
  }

  public PdfCaptureSelection getCapture() { return capture; }
  public HtmlPdfInput setCapture(PdfCaptureSelection value) {
    this.capture = value;
    return this;
  }

  public String getHtml() { return html; }
  public HtmlPdfInput setHtml(String value) {
    this.html = value;
    return this;
  }

  public String getCss() { return css; }
  public HtmlPdfInput setCss(String value) {
    this.css = value;
    return this;
  }

  public Double getScale() { return scale; }
  public HtmlPdfInput setScale(Double value) {
    this.scale = value;
    return this;
  }

  public String getCssMedia() { return cssMedia; }
  public HtmlPdfInput setCssMedia(String value) {
    this.cssMedia = value;
    return this;
  }

  public Boolean getPrintBackground() { return printBackground; }
  public HtmlPdfInput setPrintBackground(Boolean value) {
    this.printBackground = value;
    return this;
  }
}
