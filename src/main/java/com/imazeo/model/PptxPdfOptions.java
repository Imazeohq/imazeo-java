package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** PPTX rendering settings applied before the output PDF layout. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PptxPdfOptions {
  private Integer page;
  private Double scale;
  private String engine;

  public Integer getPage() { return page; }
  public PptxPdfOptions setPage(Integer value) {
    this.page = value;
    return this;
  }

  public Double getScale() { return scale; }
  public PptxPdfOptions setScale(Double value) {
    this.scale = value;
    return this;
  }

  public String getEngine() { return engine; }
  public PptxPdfOptions setEngine(String value) {
    this.engine = value;
    return this;
  }
}
