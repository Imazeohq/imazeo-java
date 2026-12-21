package com.imazeo.model;

/** Complete PDF bytes in both modes. A preview can also include a PNG and page information. */
public record PdfDocumentResult(
    byte[] pdf,
    byte[] firstPage,
    Integer pageCount,
    Integer previewPageNumber,
    String requestId) {}
