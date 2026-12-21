package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/** Supply text or an image. Opacity is an integer percentage. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class PdfWatermarkOptions {
  private String text;
  private UploadSource image;
  private String position;
  private String ranges;
  private Integer opacity;
  private Integer rotation;
  private Integer size;
  private String font;
  private Integer fontSize;
  private String color;
  private Boolean preview;

  public String getText() { return text; }
  public PdfWatermarkOptions setText(String value) {
    this.text = value;
    return this;
  }

  public UploadSource getImage() { return image; }
  public PdfWatermarkOptions setImage(UploadSource value) {
    this.image = value;
    return this;
  }

  public String getPosition() { return position; }
  public PdfWatermarkOptions setPosition(String value) {
    this.position = value;
    return this;
  }

  public String getRanges() { return ranges; }
  public PdfWatermarkOptions setRanges(String value) {
    this.ranges = value;
    return this;
  }

  public Integer getOpacity() { return opacity; }
  public PdfWatermarkOptions setOpacity(Integer value) {
    this.opacity = value;
    return this;
  }

  public Integer getRotation() { return rotation; }
  public PdfWatermarkOptions setRotation(Integer value) {
    this.rotation = value;
    return this;
  }

  public Integer getSize() { return size; }
  public PdfWatermarkOptions setSize(Integer value) {
    this.size = value;
    return this;
  }

  public String getFont() { return font; }
  public PdfWatermarkOptions setFont(String value) {
    this.font = value;
    return this;
  }

  public Integer getFontSize() { return fontSize; }
  public PdfWatermarkOptions setFontSize(Integer value) {
    this.fontSize = value;
    return this;
  }

  public String getColor() { return color; }
  public PdfWatermarkOptions setColor(String value) {
    this.color = value;
    return this;
  }

  public Boolean getPreview() { return preview; }
  public PdfWatermarkOptions setPreview(Boolean value) {
    this.preview = value;
    return this;
  }
}
