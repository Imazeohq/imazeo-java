package com.imazeo.model;

/** One-based source and page with a rotation of 0, 90, 180 or 270 degrees. */
public record PdfPageEdit(int page, int rotation, int source) {
  public PdfPageEdit(int page) {
    this(page, 0, 1);
  }

  public PdfPageEdit {
    if (page < 1 || source < 1 || rotation < 0 || rotation > 270 || rotation % 90 != 0) {
      throw new IllegalArgumentException("Invalid page, source or rotation");
    }
  }
}
