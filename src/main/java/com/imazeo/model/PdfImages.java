package com.imazeo.model;

import java.util.List;

/** Embedded images extracted from the selected pages. */
public record PdfImages(
    List<PdfExtractedImage> images) {}
