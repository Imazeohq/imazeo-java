package com.imazeo.model;

import java.util.List;

/** Available AcroForm controls and document flags. */
public record PdfFormSource(
    List<PdfFormField> fields,
    boolean signed,
    boolean xfa) {}
