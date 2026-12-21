package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Omit a field to preserve it or supply an empty string to clear it. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PdfMetadata {
  private String title;
  private String author;
  private String subject;
  private String keywords;

  public String getTitle() { return title; }
  public PdfMetadata setTitle(String value) {
    this.title = value;
    return this;
  }

  public String getAuthor() { return author; }
  public PdfMetadata setAuthor(String value) {
    this.author = value;
    return this;
  }

  public String getSubject() { return subject; }
  public PdfMetadata setSubject(String value) {
    this.subject = value;
    return this;
  }

  public String getKeywords() { return keywords; }
  public PdfMetadata setKeywords(String value) {
    this.keywords = value;
    return this;
  }
}
