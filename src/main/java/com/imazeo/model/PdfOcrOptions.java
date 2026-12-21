package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** OCR language (eng, spa, fra), quality (standard, high) and page selection. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PdfOcrOptions {
  private String language;
  private String recognitionQuality;
  private String ranges;
  private Boolean preview;

  public String getLanguage() { return language; }
  public PdfOcrOptions setLanguage(String value) {
    this.language = value;
    return this;
  }

  public String getRecognitionQuality() { return recognitionQuality; }
  public PdfOcrOptions setRecognitionQuality(String value) {
    this.recognitionQuality = value;
    return this;
  }

  public String getRanges() { return ranges; }
  public PdfOcrOptions setRanges(String value) {
    this.ranges = value;
    return this;
  }

  public Boolean getPreview() { return preview; }
  public PdfOcrOptions setPreview(Boolean value) {
    this.preview = value;
    return this;
  }
}
