package com.imazeo.model;

/** Crop edges in thousandths of the displayed page from the upper left. */
public record PdfBox(
    int left,
    int top,
    int right,
    int bottom) {}
