package com.imazeo.model;

/** Additional document properties returned by PDF inspection. */
public record PdfInspectionDetails(
    String title,
    String author,
    String subject,
    String keywords,
    boolean signed,
    long fileBytes,
    String version,
    String creator,
    String producer,
    String createdAt,
    String modifiedAt,
    String formType,
    boolean tagged,
    boolean linearized,
    boolean portfolio) {}
