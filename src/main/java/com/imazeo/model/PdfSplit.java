package com.imazeo.model;

import java.util.List;

/** Individual files produced by splitting a PDF. */
public record PdfSplit(
    List<PdfPart> parts) {}
