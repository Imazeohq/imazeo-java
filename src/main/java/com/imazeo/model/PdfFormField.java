package com.imazeo.model;

import java.util.List;

/** Current form value, available choices and editability. */
public record PdfFormField(
    String name,
    String type,
    Object value,
    boolean editable,
    String label,
    String reason,
    Boolean multiline,
    Integer maxLength,
    Boolean multiple,
    List<PdfFormOption> options) {}
