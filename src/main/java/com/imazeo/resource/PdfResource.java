package com.imazeo.resource;

import com.fasterxml.jackson.databind.JsonNode;
import com.imazeo.Version;
import com.imazeo.http.JsonSuccess;
import com.imazeo.http.MultipartBody;
import com.imazeo.http.Transport;
import com.imazeo.error.NetworkError;
import com.imazeo.model.*;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** PDF tools resource. */
public final class PdfResource extends ProjectResource {
  public PdfResource(Transport http, Supplier<String> projectId) {
    super(http, projectId);
  }

  public PdfInfo info(byte[] data) {
    return info(UploadSource.of(data), null);
  }

  public PdfInfo info(UploadSource source) {
    return info(source, null);
  }

  public PdfInfo info(UploadSource source, String filename) {
    return info(source, filename, null);
  }

  public PdfInfo info(UploadSource source, String filename, ProcessingOptions processing) {
    String pid = projectId.get();
    PreparedUpload prepared =
        PreparedUpload.prepare(
            source, filename != null ? filename : "document.pdf", "application/pdf");
    MultipartBody form = MultipartBody.builder().addFile("file", prepared).build();
    String url = http.path("projects", pid, "tools", "pdf", "info");
    return http.requestMultipartJson(
            "POST", url, form, null, PdfInfo.class, Version.PDF_TIMEOUT_MS, headers(processing))
        .data();
  }

  public PdfRenderResult render(byte[] data) {
    return render(UploadSource.of(data), new PdfRenderOptions());
  }

  public PdfRenderResult render(UploadSource source, PdfRenderOptions options) {
    return render(source, options, null);
  }

  public PdfRenderResult render(UploadSource source, PdfRenderOptions options, ProcessingOptions processing) {
    PdfRenderOptions opts = options != null ? options : new PdfRenderOptions();
    String pid = projectId.get();
    PreparedUpload prepared =
        PreparedUpload.prepare(
            source,
            opts.filename() != null ? opts.filename() : "document.pdf",
            "application/pdf");
    MultipartBody form = MultipartBody.builder().addFile("file", prepared).build();
    Map<String, String> q = new LinkedHashMap<>();
    if (opts.pages() != null) q.put("pages", opts.pages());
    if (opts.rangeStart() != null) q.put("rangeStart", String.valueOf(opts.rangeStart()));
    if (opts.rangeEnd() != null) q.put("rangeEnd", String.valueOf(opts.rangeEnd()));
    if (opts.all() != null) q.put("all", String.valueOf(opts.all()));
    if (opts.format() != null) q.put("format", opts.format());
    if (opts.scale() != null) q.put("scale", String.valueOf(opts.scale()));
    if (opts.quality() != null) q.put("quality", String.valueOf(opts.quality()));
    String url =
        Transport.appendQuery(http.path("projects", pid, "tools", "pdf", "render"), q);
    Object result =
        http.requestMultipartBinary("POST", url, form, null, Version.PDF_TIMEOUT_MS, headers(processing));
    if (result instanceof BinaryResult binary) {
      return PdfRenderResult.binary(binary);
    }
    @SuppressWarnings("unchecked")
    JsonSuccess<JsonNode> json = (JsonSuccess<JsonNode>) result;
    List<PdfRenderPage> pages = new ArrayList<>();
    JsonNode data = json.data();
    if (data != null && data.has("pages") && data.get("pages").isArray()) {
      for (JsonNode node : data.get("pages")) {
        pages.add(http.mapper().convertValue(node, PdfRenderPage.class));
      }
    }
    return PdfRenderResult.pages(pages, json.meta().requestId());
  }

  public BinaryResult merge(List<UploadSource> sources) {
    return merge(sources, null);
  }

  public BinaryResult merge(List<UploadSource> sources, ProcessingOptions processing) {
    if (sources == null || sources.isEmpty()) {
      throw new IllegalArgumentException("At least one PDF is required");
    }
    String pid = projectId.get();
    MultipartBody.Builder form = MultipartBody.builder();
    for (int i = 0; i < sources.size(); i++) {
      PreparedUpload prepared =
          PreparedUpload.prepare(
              sources.get(i), "file-" + (i + 1) + ".pdf", "application/pdf");
      form.addFile("file", prepared);
    }
    String url = http.path("projects", pid, "tools", "pdf", "merge");
    Object result =
        http.requestMultipartBinary("POST", url, form.build(), null, Version.PDF_TIMEOUT_MS, headers(processing));
    if (!(result instanceof BinaryResult binary)) {
      throw new IllegalStateException("Expected PDF binary response from merge");
    }
    return binary;
  }

  public BinaryResult extract(UploadSource source, PdfExtractOptions options) {
    return extract(source, options, null);
  }

  public BinaryResult extract(UploadSource source, PdfExtractOptions options, ProcessingOptions processing) {
    if (options == null) {
      throw new IllegalArgumentException("extract options are required");
    }
    String pid = projectId.get();
    PreparedUpload prepared =
        PreparedUpload.prepare(
            source,
            options.filename() != null ? options.filename() : "document.pdf",
            "application/pdf");
    MultipartBody form = MultipartBody.builder().addFile("file", prepared).build();
    Map<String, String> q = new LinkedHashMap<>();
    if (options.pages() != null) q.put("pages", options.pages());
    if (options.rangeStart() != null) q.put("rangeStart", String.valueOf(options.rangeStart()));
    if (options.rangeEnd() != null) q.put("rangeEnd", String.valueOf(options.rangeEnd()));
    String url =
        Transport.appendQuery(http.path("projects", pid, "tools", "pdf", "extract"), q);
    Object result =
        http.requestMultipartBinary("POST", url, form, null, Version.PDF_TIMEOUT_MS, headers(processing));
    if (!(result instanceof BinaryResult binary)) {
      throw new IllegalStateException("Expected PDF binary response from extract");
    }
    return binary;
  }

  private String tool(String action, Map<String, String> query) {
    var parts = new ArrayList<>(List.of("tools", "pdf"));
    parts.addAll(Arrays.asList(action.split("/")));
    return url(parts.toArray(String[]::new), query);
  }

  private MultipartBody.Builder upload(UploadSource source) {
    return MultipartBody.builder().addFile("file",
        PreparedUpload.prepare(source, "document.pdf", "application/pdf"));
  }

  private <T> T read(String action, UploadSource source, Map<String, String> query,
      Class<T> type, ProcessingOptions processing) {
    return http.requestMultipartJson("POST", tool(action, query), upload(source).build(), null,
        type, Version.PDF_TIMEOUT_MS, headers(processing)).data();
  }

  private Object submit(String action, MultipartBody.Builder form, Map<String, String> query,
      ProcessingOptions processing) {
    return http.requestMultipartBinary("POST", tool(action, query), form.build(), null,
        Version.PDF_TIMEOUT_MS, headers(processing));
  }

  private BinaryResult download(String action, MultipartBody.Builder form, Map<String, String> query,
      ProcessingOptions processing) {
    Object result = submit(action, form, query, processing);
    if (result instanceof BinaryResult binary) return binary;
    throw new IllegalStateException("Expected binary output from PDF " + action);
  }

  private PdfDocumentResult document(Object result) {
    if (result instanceof BinaryResult file) {
      return new PdfDocumentResult(file.data(), null, null, null, file.requestId());
    }
    JsonSuccess<?> json = (JsonSuccess<?>) result;
    String id = json.meta().requestId();
    try {
      var preview = http.mapper().convertValue(json.data(), PdfDocumentResult.class);
      if (preview.pdf() == null || preview.pdf().length == 0) {
        throw new IllegalArgumentException("Missing PDF bytes");
      }
      return new PdfDocumentResult(preview.pdf(), preview.firstPage(), preview.pageCount(),
          preview.previewPageNumber(), id);
    } catch (IllegalArgumentException e) {
      throw new NetworkError("Invalid PDF preview", id, e);
    }
  }

  private static Map<String, String> parameter(String key, Object value) {
    return value == null ? Map.of() : Map.of(key, value.toString());
  }

  private static Map<String, String> preview(boolean enabled) {
    return parameter("preview", enabled);
  }

  /** Read current metadata and security flags. */
  public PdfMetadataSource metadataSource(UploadSource source) {
    return read("metadata/source", source, null, PdfMetadataSource.class, null);
  }

  /** Inspect form fields and available choices. */
  public PdfFormSource formFieldsSource(UploadSource source) {
    return read("form-fields/source", source, null, PdfFormSource.class, null);
  }

  /** Load page thumbnails in document order. */
  public PdfThumbnails thumbnails(UploadSource source) {
    return read("organize/thumbnails", source, null, PdfThumbnails.class, null);
  }

  /** Render a one-based page for cropping. */
  public PdfPageSource cropSource(UploadSource source, int page) {
    return read("crop/source", source, parameter("page", page), PdfPageSource.class, null);
  }

  /** Render a one-based page for redaction. */
  public PdfPageSource redactSource(UploadSource source, int page) {
    return read("redact/source", source, parameter("page", page), PdfPageSource.class, null);
  }

  /** Extract embedded images as PNG bytes. */
  public PdfImages images(UploadSource source, String ranges) {
    return images(source, ranges, null);
  }

  public PdfImages images(UploadSource source, String ranges, ProcessingOptions processing) {
    return read("images", source, parameter("ranges", ranges), PdfImages.class, processing);
  }

  /** Pass null for individual pages or specify grouped ranges. */
  public PdfSplit split(UploadSource source, String ranges) {
    return split(source, ranges, null);
  }

  public PdfSplit split(UploadSource source, String ranges, ProcessingOptions processing) {
    var params = ranges == null || ranges.isBlank()
        ? Map.of("splitMode", "pages")
        : Map.of("splitMode", "ranges", "ranges", ranges);
    return read("split", source, params, PdfSplit.class, processing);
  }

  /** Compress using lossless, balanced or strong settings. */
  public BinaryResult compress(UploadSource source, String level) {
    return compress(source, level, null);
  }

  public BinaryResult compress(UploadSource source, String level, ProcessingOptions processing) {
    return download("compress", upload(source), parameter("level", level), processing);
  }

  /** Extract UTF-8 text from selected pages. */
  public BinaryResult text(UploadSource source, String ranges) {
    return text(source, ranges, null);
  }

  public BinaryResult text(UploadSource source, String ranges, ProcessingOptions processing) {
    return download("text", upload(source), parameter("ranges", ranges), processing);
  }

  /** Require a password to open a PDF. */
  public BinaryResult protect(UploadSource source, String password) {
    return protect(source, password, null);
  }

  public BinaryResult protect(UploadSource source, String password,
      ProcessingOptions processing) {
    return download("protect", upload(source).addField("password", password), null, processing);
  }

  /** Remove encryption using the current password. */
  public BinaryResult unlock(UploadSource source, String password) {
    return unlock(source, password, null);
  }

  public BinaryResult unlock(UploadSource source, String password,
      ProcessingOptions processing) {
    return download("unlock", upload(source).addField("password", password), null, processing);
  }

  /** Reorder and rotate pages from one or more PDF files. */
  public BinaryResult organize(List<UploadSource> sources, List<PdfPageEdit> pages) {
    return organize(sources, pages, null);
  }

  public BinaryResult organize(List<UploadSource> sources, List<PdfPageEdit> pages,
      ProcessingOptions processing) {
    if (sources.isEmpty() || sources.size() > 10 || pages.isEmpty()) {
      throw new IllegalArgumentException("Provide 1 to 10 PDFs and at least one page");
    }
    String layout = pages.stream().map(page -> {
      if (page.source() > sources.size()) {
        throw new IllegalArgumentException("Page references an unknown source");
      }
      String prefix = page.source() == 1 ? "" : page.source() + "/";
      return prefix + page.page() + ":" + page.rotation();
    }).collect(Collectors.joining(","));
    var form = MultipartBody.builder();
    for (int i = 0; i < sources.size(); i++) {
      form.addFile("file", PreparedUpload.prepare(sources.get(i),
          "file-" + (i + 1) + ".pdf", "application/pdf"));
    }
    return download("organize", form, parameter("layout", layout), processing);
  }

  /** Update selected metadata fields. An empty string clears a field. */
  public PdfDocumentResult metadata(UploadSource source, PdfMetadata metadata, boolean preview) {
    return metadata(source, metadata, preview, null);
  }

  public PdfDocumentResult metadata(UploadSource source, PdfMetadata metadata, boolean preview,
      ProcessingOptions processing) {
    var form = upload(source);
    query(metadata).forEach(form::addField);
    return document(submit("metadata", form, preview(preview), processing));
  }

  /** Fill editable form fields while preserving explicit null values. */
  public PdfDocumentResult formFields(UploadSource source, List<PdfFormChange> values,
      boolean preview) {
    return formFields(source, values, preview, null);
  }

  public PdfDocumentResult formFields(UploadSource source, List<PdfFormChange> values,
      boolean preview, ProcessingOptions processing) {
    var form = upload(source).addField("values", encodeField(values));
    return document(submit("form-fields", form, preview(preview), processing));
  }

  /** Redact page-specific boxes. */
  public PdfDocumentResult redact(UploadSource source, List<PdfRedactionBox> boxes,
      boolean preview) {
    return redact(source, boxes, preview, null);
  }

  public PdfDocumentResult redact(UploadSource source, List<PdfRedactionBox> boxes,
      boolean preview, ProcessingOptions processing) {
    var form = upload(source).addField("boxes", encodeField(boxes));
    return document(submit("redact", form, preview(preview), processing));
  }

  /** Repair a document and optionally return a preview. */
  public PdfDocumentResult repair(UploadSource source, boolean preview) {
    return repair(source, preview, null);
  }

  public PdfDocumentResult repair(UploadSource source, boolean preview,
      ProcessingOptions processing) {
    return document(submit("repair", upload(source), preview(preview), processing));
  }

  /** Convert to PDF/A part 1, 2 or 3. */
  public PdfDocumentResult pdfA(UploadSource source, int part, boolean preview) {
    return pdfA(source, part, preview, null);
  }

  public PdfDocumentResult pdfA(UploadSource source, int part, boolean preview,
      ProcessingOptions processing) {
    var params = Map.of("part", Integer.toString(part), "preview", Boolean.toString(preview));
    return document(submit("pdfa", upload(source), params, processing));
  }

  /** Flatten forms, annotations or both. */
  public PdfDocumentResult flatten(UploadSource source, String target, boolean preview) {
    return flatten(source, target, preview, null);
  }

  public PdfDocumentResult flatten(UploadSource source, String target, boolean preview,
      ProcessingOptions processing) {
    var params = new LinkedHashMap<>(preview(preview));
    params.put("target", target);
    return document(submit("flatten", upload(source), params, processing));
  }

  /** Change the visible area of the selected pages. */
  public PdfDocumentResult crop(UploadSource source, PdfBox box, String ranges,
      boolean preview) {
    return crop(source, box, ranges, preview, null);
  }

  public PdfDocumentResult crop(UploadSource source, PdfBox box, String ranges,
      boolean preview, ProcessingOptions processing) {
    var params = new LinkedHashMap<>(preview(preview));
    params.put("ranges", ranges);
    params.put("cropBox", box.left() + "," + box.top() + "," + box.right() + "," + box.bottom());
    return document(submit("crop", upload(source), params, processing));
  }

  /** Add searchable text to selected pages. */
  public PdfDocumentResult ocr(UploadSource source, PdfOcrOptions options) {
    return ocr(source, options, null);
  }

  public PdfDocumentResult ocr(UploadSource source, PdfOcrOptions options,
      ProcessingOptions processing) {
    return document(submit("ocr", upload(source), query(options), processing));
  }

  /** Add page numbers with optional styling and page selection. */
  public PdfDocumentResult pageNumbers(UploadSource source, PdfPageNumbersOptions options) {
    return pageNumbers(source, options, null);
  }

  public PdfDocumentResult pageNumbers(UploadSource source, PdfPageNumbersOptions options,
      ProcessingOptions processing) {
    return document(submit("page-numbers", upload(source), query(options), processing));
  }

  /** Resize to a standard or custom paper size. */
  public PdfDocumentResult resize(UploadSource source, PdfResizeOptions options) {
    return resize(source, options, null);
  }

  public PdfDocumentResult resize(UploadSource source, PdfResizeOptions options,
      ProcessingOptions processing) {
    if ("custom".equals(options.getPageSize())) {
      if (options.getWidthMm() == null || options.getHeightMm() == null
          || options.getOrientation() != null) {
        throw new IllegalArgumentException("Custom sizes require width and height without orientation");
      }
    } else if (options.getWidthMm() != null || options.getHeightMm() != null
        || !("A4".equals(options.getPageSize()) || "Letter".equals(options.getPageSize()))) {
      throw new IllegalArgumentException("Choose A4, Letter or custom with dimensions");
    }
    return document(submit("resize", upload(source), query(options), processing));
  }

  /** Place text or an image on selected pages. */
  public PdfDocumentResult watermark(UploadSource source, PdfWatermarkOptions options) {
    return watermark(source, options, null);
  }

  public PdfDocumentResult watermark(UploadSource source, PdfWatermarkOptions options,
      ProcessingOptions processing) {
    boolean text = options.getText() != null;
    if (text == (options.getImage() != null)) {
      throw new IllegalArgumentException("Provide exactly one watermark text or image");
    }
    var form = upload(source);
    var params = new LinkedHashMap<String, String>();
    params.put("type", text ? "text" : "image");
    params.put("position", options.getPosition());
    params.put("ranges", options.getRanges());
    params.putAll(parameter("opacity", options.getOpacity()));
    params.putAll(parameter("rotation", options.getRotation()));
    params.putAll(parameter("preview", options.getPreview()));
    if (text) {
      if (options.getSize() != null) throw new IllegalArgumentException("Size applies to images");
      form.addField("text", options.getText());
      params.put("font", options.getFont());
      params.put("color", options.getColor());
      params.putAll(parameter("fontSize", options.getFontSize()));
    } else {
      if (options.getFont() != null || options.getFontSize() != null || options.getColor() != null) {
        throw new IllegalArgumentException("Font and color apply to text");
      }
      form.addFile("image", PreparedUpload.prepare(options.getImage(), "watermark.png", "image/png"));
      params.putAll(parameter("size", options.getSize()));
    }
    return document(submit("watermark", form, params, processing));
  }

  private PdfDocumentResult office(String engine, UploadSource source, Object options,
      PdfLayout pdf, ProcessingOptions processing) {
    var form = MultipartBody.builder();
    if (pdf != null) form.addField("pdf", encodeField(pdf));
    form.addFile("file", PreparedUpload.prepare(source, "document." + engine, null));
    return document(submit(engine + "-to-pdf", form, query(options), processing));
  }

  /** Render DOCX to PDF with separate source and output settings. */
  public PdfDocumentResult docxToPdf(UploadSource source, DocxPdfOptions options,
      PdfLayout pdf) {
    return docxToPdf(source, options, pdf, null);
  }

  public PdfDocumentResult docxToPdf(UploadSource source, DocxPdfOptions options,
      PdfLayout pdf, ProcessingOptions processing) {
    return office("docx", source, options, pdf, processing);
  }

  /** Render XLSX to PDF with separate source and output settings. */
  public PdfDocumentResult xlsxToPdf(UploadSource source, XlsxPdfOptions options,
      PdfLayout pdf) {
    return xlsxToPdf(source, options, pdf, null);
  }

  public PdfDocumentResult xlsxToPdf(UploadSource source, XlsxPdfOptions options,
      PdfLayout pdf, ProcessingOptions processing) {
    return office("xlsx", source, options, pdf, processing);
  }

  /** Render PPTX to PDF with separate source and output settings. */
  public PdfDocumentResult pptxToPdf(UploadSource source, PptxPdfOptions options,
      PdfLayout pdf) {
    return pptxToPdf(source, options, pdf, null);
  }

  public PdfDocumentResult pptxToPdf(UploadSource source, PptxPdfOptions options,
      PdfLayout pdf, ProcessingOptions processing) {
    return office("pptx", source, options, pdf, processing);
  }

  /** Render embedded HTML and CSS directly to PDF. */
  public PdfDocumentResult htmlToPdf(HtmlPdfInput input) {
    return htmlToPdf(input, null);
  }

  public PdfDocumentResult htmlToPdf(HtmlPdfInput input, ProcessingOptions processing) {
    String path = tool("html-to-pdf", null);
    return document(http.requestMedia("POST", path, input, Version.PDF_TIMEOUT_MS, headers(processing)));
  }

  /** Render a public website directly to PDF. */
  public PdfDocumentResult websiteToPdf(WebsitePdfInput input) {
    return websiteToPdf(input, null);
  }

  public PdfDocumentResult websiteToPdf(WebsitePdfInput input, ProcessingOptions processing) {
    String path = tool("website-to-pdf", null);
    return document(http.requestMedia("POST", path, input, Version.PDF_TIMEOUT_MS, headers(processing)));
  }

  /** Render a stored image or public image URL directly to PDF. */
  public PdfDocumentResult imageToPdf(ImagePdfInput input) {
    return imageToPdf(input, null);
  }

  public PdfDocumentResult imageToPdf(ImagePdfInput input, ProcessingOptions processing) {
    if ((input.getImageId() == null) == (input.getUrl() == null)) {
      throw new IllegalArgumentException("Specify exactly one image ID or URL");
    }
    TransformSpec transform = input.getTransform();
    if (transform != null && (transform.getFormat() != null || transform.getQuality() != null)) {
      throw new IllegalArgumentException("Image-to-PDF does not accept format or quality");
    }
    String path = url(new String[]{"transforms", "pdf"}, null);
    return document(http.requestMedia("POST", path, input, Version.PDF_TIMEOUT_MS, headers(processing)));
  }
}
