package com.imazeo.resource;

import com.imazeo.Version;
import com.imazeo.http.*;
import com.imazeo.model.*;
import java.util.*;
import java.util.function.Supplier;

public final class ConversionsResource extends ProjectResource {
  public ConversionsResource(Transport http, Supplier<String> projectId) {
    super(http, projectId);
  }

  public ConversionCapabilities capabilities() {
    return json("GET", new String[]{"conversions", "capabilities"}, null, null, null, ConversionCapabilities.class);
  }

  public ConversionJob get(String id) {
    return json("GET", new String[]{"conversions", id}, null, null, null, ConversionJob.class);
  }

  public ConversionJob cancel(String id) {
    return json("POST", new String[]{"conversions", id, "cancel"}, null, null, null, ConversionJob.class);
  }

  public ToolArtifact save(String id) {
    return json("POST", new String[]{"conversions", id, "save"}, null, null, null, ToolArtifact.class);
  }

  public BinaryResult download(String id) {
    return binary(new String[]{"conversions", id, "download"}, null);
  }

  public List<ConversionJob> list(String engine) {
    return Arrays.asList(json("GET", new String[]{"conversions"}, null, Map.of("engine", engine), null, ConversionJob[].class));
  }

  public ConversionJob lookup(String key) {
    return json("GET", new String[]{"conversions", "lookup"}, null, Map.of("key", key), null, ConversionJob.class);
  }

  /** Capture supplied HTML and CSS directly as image bytes. */
  public BinaryResult captureHtml(HtmlCaptureInput input) {
    return captureHtml(input, null);
  }

  public BinaryResult captureHtml(HtmlCaptureInput input, ProcessingOptions processing) {
    String path = url(new String[]{"tools", "html", "capture"}, null);
    Object result = http.requestMedia("POST", path, input, Version.PDF_TIMEOUT_MS, headers(processing));
    if (result instanceof BinaryResult binary) return binary;
    throw new IllegalStateException("Expected an image from HTML capture");
  }

  private static void requireJobHeaders(ProcessingOptions request) {
    if (request == null || request.quoteId() == null || request.quoteId().isBlank()
        || request.idempotencyKey() == null || request.idempotencyKey().isBlank()) {
      throw new IllegalArgumentException("Conversion jobs require a quote ID and an idempotency key");
    }
  }

  public ConversionJob website(String sourceUrl, ProcessingOptions request, WebsiteOptions options) {
    requireJobHeaders(request);
    return json("POST", new String[]{"conversions", "website"}, Map.of("url", sourceUrl),
        query(options), request, ConversionJob.class);
  }

  private ConversionJob upload(String engine, UploadSource source, ProcessingOptions request, Object options) {
    requireJobHeaders(request);
    var prepared = PreparedUpload.prepare(source, "document." + engine, null);
    var form = MultipartBody.builder().addFile("file", prepared).build();
    String[] parts = new String[]{"conversions", engine};
    return http.requestMultipartJson("POST", url(parts, query(options)), form, prepared.byteLength(),
        ConversionJob.class, Version.DEFAULT_TIMEOUT_MS, request.headers()).data();
  }

  public ConversionJob docx(UploadSource source, ProcessingOptions request, DocxOptions options) {
    return upload("docx", source, request, options);
  }

  public ConversionJob xlsx(UploadSource source, ProcessingOptions request, XlsxOptions options) {
    return upload("xlsx", source, request, options);
  }

  public ConversionJob pptx(UploadSource source, ProcessingOptions request, PptxOptions options) {
    return upload("pptx", source, request, options);
  }
}
