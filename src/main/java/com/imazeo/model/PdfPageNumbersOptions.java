package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Page numbering, typography and optional preview. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PdfPageNumbersOptions {
  private String position;
  private String numberFormat;
  private Integer startNumber;
  private String font;
  private Integer fontSize;
  private String color;
  private String ranges;
  private Boolean preview;

  public String getPosition() { return position; }
  public PdfPageNumbersOptions setPosition(String value) {
    this.position = value;
    return this;
  }

  public String getNumberFormat() { return numberFormat; }
  public PdfPageNumbersOptions setNumberFormat(String value) {
    this.numberFormat = value;
    return this;
  }

  public Integer getStartNumber() { return startNumber; }
  public PdfPageNumbersOptions setStartNumber(Integer value) {
    this.startNumber = value;
    return this;
  }

  public String getFont() { return font; }
  public PdfPageNumbersOptions setFont(String value) {
    this.font = value;
    return this;
  }

  public Integer getFontSize() { return fontSize; }
  public PdfPageNumbersOptions setFontSize(Integer value) {
    this.fontSize = value;
    return this;
  }

  public String getColor() { return color; }
  public PdfPageNumbersOptions setColor(String value) {
    this.color = value;
    return this;
  }

  public String getRanges() { return ranges; }
  public PdfPageNumbersOptions setRanges(String value) {
    this.ranges = value;
    return this;
  }

  public Boolean getPreview() { return preview; }
  public PdfPageNumbersOptions setPreview(Boolean value) {
    this.preview = value;
    return this;
  }
}
