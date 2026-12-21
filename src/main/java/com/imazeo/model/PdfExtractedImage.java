package com.imazeo.model;

/** A decoded PNG with page and dimensions. */
public record PdfExtractedImage(
    int page,
    int width,
    int height,
    byte[] png) {}
