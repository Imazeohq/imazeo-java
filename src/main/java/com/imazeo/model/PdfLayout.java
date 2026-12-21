package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** PDF paper, margins in millimeters, password and optional preview. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PdfLayout {
  private String paperSize;
  private String orientation;
  private Double marginTop;
  private Double marginRight;
  private Double marginBottom;
  private Double marginLeft;
  private String password;
  private Boolean preview;

  public String getPaperSize() { return paperSize; }
  public PdfLayout setPaperSize(String value) {
    this.paperSize = value;
    return this;
  }

  public String getOrientation() { return orientation; }
  public PdfLayout setOrientation(String value) {
    this.orientation = value;
    return this;
  }

  public Double getMarginTop() { return marginTop; }
  public PdfLayout setMarginTop(Double value) {
    this.marginTop = value;
    return this;
  }

  public Double getMarginRight() { return marginRight; }
  public PdfLayout setMarginRight(Double value) {
    this.marginRight = value;
    return this;
  }

  public Double getMarginBottom() { return marginBottom; }
  public PdfLayout setMarginBottom(Double value) {
    this.marginBottom = value;
    return this;
  }

  public Double getMarginLeft() { return marginLeft; }
  public PdfLayout setMarginLeft(Double value) {
    this.marginLeft = value;
    return this;
  }

  public String getPassword() { return password; }
  public PdfLayout setPassword(String value) {
    this.password = value;
    return this;
  }

  public Boolean getPreview() { return preview; }
  public PdfLayout setPreview(Boolean value) {
    this.preview = value;
    return this;
  }
}
