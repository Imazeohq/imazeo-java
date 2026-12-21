package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Choose A4, Letter or custom dimensions in millimeters. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PdfResizeOptions {
  private String pageSize;
  private String orientation;
  private Double widthMm;
  private Double heightMm;
  private String scaling;
  private String ranges;
  private Boolean preview;

  public String getPageSize() { return pageSize; }
  public PdfResizeOptions setPageSize(String value) {
    this.pageSize = value;
    return this;
  }

  public String getOrientation() { return orientation; }
  public PdfResizeOptions setOrientation(String value) {
    this.orientation = value;
    return this;
  }

  public Double getWidthMm() { return widthMm; }
  public PdfResizeOptions setWidthMm(Double value) {
    this.widthMm = value;
    return this;
  }

  public Double getHeightMm() { return heightMm; }
  public PdfResizeOptions setHeightMm(Double value) {
    this.heightMm = value;
    return this;
  }

  public String getScaling() { return scaling; }
  public PdfResizeOptions setScaling(String value) {
    this.scaling = value;
    return this;
  }

  public String getRanges() { return ranges; }
  public PdfResizeOptions setRanges(String value) {
    this.ranges = value;
    return this;
  }

  public Boolean getPreview() { return preview; }
  public PdfResizeOptions setPreview(Boolean value) {
    this.preview = value;
    return this;
  }
}
