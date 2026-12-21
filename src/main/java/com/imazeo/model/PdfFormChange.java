package com.imazeo.model;

/** Supply a string, Boolean, list of export values or null to clear a single choice. */
public record PdfFormChange(
    String name,
    Object value) {}
