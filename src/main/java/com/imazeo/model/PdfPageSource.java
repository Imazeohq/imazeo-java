package com.imazeo.model;

/** A PNG page for selecting a crop or redaction. */
public record PdfPageSource(
    int pageNumber,
    int pageCount,
    byte[] png) {}
