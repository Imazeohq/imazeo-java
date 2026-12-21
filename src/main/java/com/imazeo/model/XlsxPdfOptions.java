package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** XLSX rendering settings applied before the output PDF layout. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class XlsxPdfOptions {
  private Integer page;
  private Double scale;
  private String engine;
  private Integer sheet;
  private String renderMode;
  private String range;
  private Boolean showGridLines;
  private String paperSize;

  public Integer getPage() { return page; }
  public XlsxPdfOptions setPage(Integer value) {
    this.page = value;
    return this;
  }

  public Double getScale() { return scale; }
  public XlsxPdfOptions setScale(Double value) {
    this.scale = value;
    return this;
  }

  public String getEngine() { return engine; }
  public XlsxPdfOptions setEngine(String value) {
    this.engine = value;
    return this;
  }

  public Integer getSheet() { return sheet; }
  public XlsxPdfOptions setSheet(Integer value) {
    this.sheet = value;
    return this;
  }

  public String getRenderMode() { return renderMode; }
  public XlsxPdfOptions setRenderMode(String value) {
    this.renderMode = value;
    return this;
  }

  public String getRange() { return range; }
  public XlsxPdfOptions setRange(String value) {
    this.range = value;
    return this;
  }

  public Boolean getShowGridLines() { return showGridLines; }
  public XlsxPdfOptions setShowGridLines(Boolean value) {
    this.showGridLines = value;
    return this;
  }

  public String getPaperSize() { return paperSize; }
  public XlsxPdfOptions setPaperSize(String value) {
    this.paperSize = value;
    return this;
  }
}
