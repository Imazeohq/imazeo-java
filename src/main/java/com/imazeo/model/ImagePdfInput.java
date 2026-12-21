package com.imazeo.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

/** Supply one image ID or URL. Omit image format and quality. */
@JsonInclude(JsonInclude.Include.NON_NULL)
public final class ImagePdfInput {
  @JsonUnwrapped
  private PdfLayout layout;
  private String imageId;
  private String url;
  private Integer maxOutputBytes;
  private TransformSpec transform;

  public PdfLayout getLayout() { return layout; }
  public ImagePdfInput setLayout(PdfLayout value) {
    this.layout = value;
    return this;
  }

  public String getImageId() { return imageId; }
  public ImagePdfInput setImageId(String value) {
    this.imageId = value;
    return this;
  }

  public String getUrl() { return url; }
  public ImagePdfInput setUrl(String value) {
    this.url = value;
    return this;
  }

  public Integer getMaxOutputBytes() { return maxOutputBytes; }
  public ImagePdfInput setMaxOutputBytes(Integer value) {
    this.maxOutputBytes = value;
    return this;
  }

  public TransformSpec getTransform() { return transform; }
  public ImagePdfInput setTransform(TransformSpec value) {
    this.transform = value;
    return this;
  }
}
