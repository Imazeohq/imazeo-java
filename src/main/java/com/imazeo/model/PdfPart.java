package com.imazeo.model;

/** A decoded PDF and its inclusive page range. */
public record PdfPart(
    int start,
    int end,
    byte[] pdf) {}
