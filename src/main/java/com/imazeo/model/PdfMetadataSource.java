package com.imazeo.model;

/** Current metadata and signature and encryption flags. */
public record PdfMetadataSource(
    String title,
    String author,
    String subject,
    String keywords,
    boolean signed,
    boolean encrypted) {}
