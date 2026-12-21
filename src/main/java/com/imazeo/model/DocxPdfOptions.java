package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** DOCX rendering settings applied before the output PDF layout. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class DocxPdfOptions {
  private Integer page;
  private Double scale;
  private Boolean fitSinglePage;
  private Boolean honorWordPageBreaks;
  private Boolean renderHeaders;
  private Boolean renderFooters;
  private Boolean renderFootnotes;
  private Boolean renderEndnotes;
  private Boolean repairBrokenRelationships;
  private Boolean unwrapSdt;
  private Boolean collapseMcAlternate;
  private Boolean ignoreImageWrap;
  private Boolean ignoreTableWrap;
  private Boolean applyWordChrome;
  private Boolean normalizeTheme;
  private Boolean renderChanges;

  public Integer getPage() { return page; }
  public DocxPdfOptions setPage(Integer value) {
    this.page = value;
    return this;
  }

  public Double getScale() { return scale; }
  public DocxPdfOptions setScale(Double value) {
    this.scale = value;
    return this;
  }

  public Boolean getFitSinglePage() { return fitSinglePage; }
  public DocxPdfOptions setFitSinglePage(Boolean value) {
    this.fitSinglePage = value;
    return this;
  }

  public Boolean getHonorWordPageBreaks() { return honorWordPageBreaks; }
  public DocxPdfOptions setHonorWordPageBreaks(Boolean value) {
    this.honorWordPageBreaks = value;
    return this;
  }

  public Boolean getRenderHeaders() { return renderHeaders; }
  public DocxPdfOptions setRenderHeaders(Boolean value) {
    this.renderHeaders = value;
    return this;
  }

  public Boolean getRenderFooters() { return renderFooters; }
  public DocxPdfOptions setRenderFooters(Boolean value) {
    this.renderFooters = value;
    return this;
  }

  public Boolean getRenderFootnotes() { return renderFootnotes; }
  public DocxPdfOptions setRenderFootnotes(Boolean value) {
    this.renderFootnotes = value;
    return this;
  }

  public Boolean getRenderEndnotes() { return renderEndnotes; }
  public DocxPdfOptions setRenderEndnotes(Boolean value) {
    this.renderEndnotes = value;
    return this;
  }

  public Boolean getRepairBrokenRelationships() { return repairBrokenRelationships; }
  public DocxPdfOptions setRepairBrokenRelationships(Boolean value) {
    this.repairBrokenRelationships = value;
    return this;
  }

  public Boolean getUnwrapSdt() { return unwrapSdt; }
  public DocxPdfOptions setUnwrapSdt(Boolean value) {
    this.unwrapSdt = value;
    return this;
  }

  public Boolean getCollapseMcAlternate() { return collapseMcAlternate; }
  public DocxPdfOptions setCollapseMcAlternate(Boolean value) {
    this.collapseMcAlternate = value;
    return this;
  }

  public Boolean getIgnoreImageWrap() { return ignoreImageWrap; }
  public DocxPdfOptions setIgnoreImageWrap(Boolean value) {
    this.ignoreImageWrap = value;
    return this;
  }

  public Boolean getIgnoreTableWrap() { return ignoreTableWrap; }
  public DocxPdfOptions setIgnoreTableWrap(Boolean value) {
    this.ignoreTableWrap = value;
    return this;
  }

  public Boolean getApplyWordChrome() { return applyWordChrome; }
  public DocxPdfOptions setApplyWordChrome(Boolean value) {
    this.applyWordChrome = value;
    return this;
  }

  public Boolean getNormalizeTheme() { return normalizeTheme; }
  public DocxPdfOptions setNormalizeTheme(Boolean value) {
    this.normalizeTheme = value;
    return this;
  }

  public Boolean getRenderChanges() { return renderChanges; }
  public DocxPdfOptions setRenderChanges(Boolean value) {
    this.renderChanges = value;
    return this;
  }
}
