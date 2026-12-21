package com.imazeo.model;

import java.util.List;

/** Page images in order. Unavailable thumbnails are null. */
public record PdfThumbnails(
    int maxPages,
    List<byte[]> thumbnails) {}
