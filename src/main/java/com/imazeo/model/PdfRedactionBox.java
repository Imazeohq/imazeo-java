package com.imazeo.model;

/** One-based page with edges in thousandths of the displayed page from the upper left. */
public record PdfRedactionBox(
    int page,
    int left,
    int top,
    int right,
    int bottom) {}
