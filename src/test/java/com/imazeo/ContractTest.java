package com.imazeo;

import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.imazeo.error.NetworkError;
import com.imazeo.http.Transport;
import com.imazeo.model.*;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ContractTest {
  private static final String ID = "2f94467a-aa1b-4bf1-b396-456eb5ed5c82";
  private static final String PROJECT = "60e7925e-254a-4fe6-b810-cd99483d053e";
  private static final String KEY = "4c590da5-4a3d-4a92-9dd7-c01780449e0b";
  private static final String SITE = "https://imazeo.com/";
  private static final ProcessingOptions PROCESSING = new ProcessingOptions(KEY, ID);
  private static final UploadSource FILE = UploadSource.of("first".getBytes(StandardCharsets.UTF_8));
  private final ObjectMapper mapper = Transport.createMapper();
  private final Set<String> seen = new HashSet<>();
  private final Map<String, String> fields = new LinkedHashMap<>();
  private final List<String> files = new ArrayList<>();
  private final MockWebServer server = new MockWebServer();
  private JsonNode spec;
  private Imazeo sdk;
  private okhttp3.HttpUrl url;

  @BeforeEach
  void setUp() throws Exception {
    try (var stream = getClass().getResourceAsStream("/META-INF/imazeo/openapi/backend.json")) {
      spec = mapper.readTree(Objects.requireNonNull(stream));
    }
    sdk = new Imazeo(Options.builder().apiKey("sdk-test").projectId(PROJECT)
        .baseUrl(server.url("/").toString()).build());
  }

  @AfterEach
  void close() throws Exception {
    server.close();
  }

  private <T> T call(Supplier<T> request, String data) throws Exception {
    var response = new MockResponse().setHeader("X-Request-ID", "req-header");
    if (data == null) {
      response.setHeader("Content-Type", "application/pdf").setBody("binary");
    } else {
      response.setHeader("Content-Type", "application/json; charset=utf-8")
          .setBody("{\"success\":true,\"data\":" + data + ",\"meta\":{\"requestId\":\"req-json\"}}");
    }
    server.enqueue(response);
    T result = request.get();
    var sent = server.takeRequest(2, TimeUnit.SECONDS);
    assertNotNull(sent);
    url = Objects.requireNonNull(sent.getRequestUrl());
    assertEquals("sdk-test", sent.getHeader("X-API-Key"));
    assertNull(sent.getHeader("Authorization"));
    String path = url.encodedPath().replace(PROJECT, "{projectId}").replace(ID, "{id}");
    String method = sent.getMethod().toLowerCase(Locale.ROOT);
    String route = method + " " + path;
    JsonNode operation = spec.path("paths").path(path).path(method);
    assertFalse(operation.isMissingNode(), route);
    seen.add(route);
    Set<String> query = new HashSet<>();
    for (var param : operation.path("parameters")) {
      String name = param.path("name").asText();
      if ("query".equals(param.path("in").asText())) {
        query.add(name);
        if (param.path("required").asBoolean()) assertNotNull(url.queryParameter(name), route + name);
      }
      if ("header".equals(param.path("in").asText())) {
        if (param.path("required").asBoolean()) assertNotNull(sent.getHeader(name), route + name);
        if (name.equalsIgnoreCase("X-Quote-ID")) assertEquals(ID, sent.getHeader(name), route);
        if (name.equalsIgnoreCase("Idempotency-Key")) assertNotNull(sent.getHeader(name), route);
      }
    }
    assertTrue(query.containsAll(url.queryParameterNames()), route + " " + url.queryParameterNames());
    fields.clear();
    files.clear();
    if (operation.has("requestBody")) {
      String type = Objects.requireNonNull(sent.getHeader("Content-Type"));
      JsonNode schema = operation.at("/requestBody/content").path(type.split(";")[0]).path("schema");
      assertFalse(schema.isMissingNode(), route + " " + type);
      String body = sent.getBody().readUtf8();
      if (type.startsWith("multipart/form-data")) {
        String boundary = type.split("boundary=")[1];
        for (String part : body.split(Pattern.quote("--" + boundary))) {
          if (!part.contains("Content-Disposition:")) continue;
          String name = part.split("name=\"", 2)[1].split("\"", 2)[0];
          String value = part.split("\r\n\r\n", 2)[1];
          value = value.substring(0, value.length() - 2);
          fields.put(name, value);
          if (name.equals("file")) files.add(value);
        }
      } else {
        schema = spec.at(schema.path("$ref").asText().substring(1));
        mapper.readTree(body).fields().forEachRemaining(e -> fields.put(e.getKey(), e.getValue().toString()));
      }
      for (String name : fields.keySet()) assertTrue(schema.path("properties").has(name), route + " " + name);
      for (var required : schema.path("required")) {
        assertTrue(fields.containsKey(required.asText()), route + " " + required);
      }
    }
    return result;
  }

  private <T> T json(Supplier<T> request) throws Exception { return call(request, "{}"); }
  private <T> T binary(Supplier<T> request) throws Exception { return call(request, null); }

  @Test
  void everyProjectOperationMatchesTheContract() throws Exception {
    json(sdk.context::get);
    json(() -> sdk.credits.quote(new CreditQuoteInput().setKind(QuoteKinds.PDF_INFO).setUnits(1)));
    json(() -> sdk.operations.get(ID));
    json(() -> sdk.operations.lookup(new ProcessingLookupInput().setKey(KEY).setKind(QuoteKinds.PDF_INFO)));
    assertInstanceOf(JsonNode.class, json(() -> sdk.operations.result(ID)));
    assertInstanceOf(BinaryResult.class, binary(() -> sdk.operations.result(ID)));
    json(() -> sdk.images.upload(FILE));
    call(sdk.images::list, "[]");
    json(() -> sdk.images.get(ID));
    binary(() -> sdk.images.download(ID));
    json(() -> sdk.images.delete(ID));
    binary(() -> sdk.transforms.create(new TransformRequest().setImageId(ID)
        .setTransform(new TransformSpec().setWidth(800)), PROCESSING));
    call(sdk.transforms::list, "[]");
    json(() -> sdk.transforms.get(ID));
    binary(() -> sdk.transforms.download(ID));
    json(() -> sdk.transforms.delete(ID));
    binary(() -> sdk.qr.generate(new QrGenerateInput(SITE), PROCESSING));
    binary(() -> sdk.barcodes.generate(new BarcodeGenerateInput("code128", "IMZ-128"), PROCESSING));
    json(() -> sdk.outputs.summary("generated"));
    call(() -> sdk.outputs.list(Map.of()), "[]");
    var input = new ArtifactSaveInput(ArtifactKinds.PDF_PROTECT, "Protected.pdf", "application/pdf", null, null);
    json(() -> sdk.artifacts.save(FILE, input, KEY));
    assertEquals(List.of("first"), files);
    assertEquals(KEY, fields.get("password"));
    assertFalse(fields.containsKey("requestSnapshot"));
    call(() -> sdk.artifacts.list(Map.of()), "[]");
    json(() -> sdk.artifacts.get(ID));
    binary(() -> sdk.artifacts.download(ID));
    json(() -> sdk.artifacts.delete(ID));
    json(sdk.dynamicCodes::capabilities);
    call(() -> sdk.dynamicCodes.list(Map.of()), "[]");
    json(() -> sdk.dynamicCodes.get(ID));
    json(() -> sdk.dynamicCodes.create(new DynamicCreateInput().setName("Docs").setDestination(SITE), KEY));
    json(() -> sdk.dynamicCodes.update(ID, new DynamicEditInput().setExpectedRevision(1)
        .setName("API docs"), UUID.randomUUID().toString()));
    json(() -> sdk.dynamicCodes.analytics(ID, Map.of()));
    binary(() -> sdk.dynamicCodes.exportAnalytics(ID, Map.of()));
    json(sdk.conversions::capabilities);
    json(() -> sdk.conversions.lookup(KEY));
    json(() -> sdk.conversions.get(ID));
    call(() -> sdk.conversions.list("docx"), "[]");
    json(() -> sdk.conversions.cancel(ID));
    json(() -> sdk.conversions.save(ID));
    binary(() -> sdk.conversions.download(ID));
    json(() -> sdk.conversions.docx(FILE, PROCESSING, null));
    json(() -> sdk.conversions.xlsx(FILE, PROCESSING, null));
    json(() -> sdk.conversions.pptx(FILE, PROCESSING, null));
    json(() -> sdk.conversions.website(SITE, PROCESSING, null));
    binary(() -> sdk.conversions.captureHtml(new HtmlCaptureInput().setHtml("<h1>Inventory</h1>"), PROCESSING));
    checkPdf();
    Set<String> expected = new HashSet<>();
    spec.path("paths").fields().forEachRemaining(path -> path.getValue().fieldNames()
        .forEachRemaining(method -> expected.add(method + " " + path.getKey())));
    assertEquals(expected, seen);
  }

  private void checkPdf() throws Exception {
    var pdf = sdk.pdf;
    var p = PROCESSING;
    var info = call(() -> pdf.info(FILE, null, p),
        "{\"pageCount\":1,\"pages\":[{\"rotation\":90}],\"details\":{\"tagged\":true}}");
    assertTrue(info.getDetails().tagged());
    assertEquals(90, info.getPages().get(0).getRotation());
    assertTrue(call(() -> pdf.metadataSource(FILE), "{\"signed\":true}").signed());
    var form = call(() -> pdf.formFieldsSource(FILE),
        "{\"fields\":[{\"name\":\"active\",\"type\":\"checkbox\",\"value\":false,\"editable\":true}]}");
    assertEquals(false, form.fields().get(0).value());
    var thumbs = call(() -> pdf.thumbnails(FILE), "{\"maxPages\":2,\"thumbnails\":[\"QQ==\",null]}");
    assertNull(thumbs.thumbnails().get(1));
    assertArrayEquals(new byte[]{65}, thumbs.thumbnails().get(0));
    String page = "{\"pageNumber\":2,\"pageCount\":2,\"png\":\"QQ==\"}";
    assertEquals(2, call(() -> pdf.cropSource(FILE, 2), page).pageNumber());
    assertArrayEquals(new byte[]{65}, call(() -> pdf.redactSource(FILE, 2), page).png());
    assertTrue(binary(() -> pdf.render(FILE, new PdfRenderOptions().pages("1"), p)).isBinary());
    var rendered = call(() -> pdf.render(FILE, new PdfRenderOptions().pages("1,2"), p),
        "{\"pages\":[{\"pageNumber\":1,\"data\":\"QQ==\"},{\"pageNumber\":2,\"data\":\"Qg==\"}]}");
    assertEquals("Qg==", rendered.pages().get(1).getData());
    var sources = List.of(FILE, UploadSource.of("second".getBytes(StandardCharsets.UTF_8)));
    binary(() -> pdf.merge(sources, p));
    binary(() -> pdf.extract(FILE, new PdfExtractOptions().pages("1"), p));
    binary(() -> pdf.organize(sources, List.of(new PdfPageEdit(3), new PdfPageEdit(1, 90, 2)), p));
    assertEquals(List.of("first", "second"), files);
    assertEquals("3:0,2/1:90", url.queryParameter("layout"));
    binary(() -> pdf.text(FILE, "1", p));
    var images = call(() -> pdf.images(FILE, "1", p), "{\"images\":[{\"page\":1,\"png\":\"QQ==\"}]}");
    assertArrayEquals(new byte[]{65}, images.images().get(0).png());
    String split = "{\"parts\":[{\"start\":1,\"end\":2,\"pdf\":\"Qg==\"}]}";
    assertArrayEquals(new byte[]{66}, call(() -> pdf.split(FILE, "1-2", p), split).parts().get(0).pdf());
    assertEquals("ranges", url.queryParameter("splitMode"));
    call(() -> pdf.split(FILE, null, p), split);
    assertEquals("pages", url.queryParameter("splitMode"));
    assertNull(url.queryParameter("ranges"));
    binary(() -> pdf.compress(FILE, "balanced", p));
    binary(() -> pdf.protect(FILE, KEY, p));
    assertEquals(KEY, fields.get("password"));
    binary(() -> pdf.unlock(FILE, KEY, p));
    assertEquals(KEY, fields.get("password"));
    binary(() -> pdf.metadata(FILE, new PdfMetadata().setTitle(""), false, p));
    assertEquals("", fields.get("title"));
    assertFalse(fields.containsKey("author"));
    binary(() -> pdf.formFields(FILE, List.of(
        new PdfFormChange("Plan", null), new PdfFormChange("Active", false)), false, p));
    assertEquals("[{\"name\":\"Plan\",\"value\":null},{\"name\":\"Active\",\"value\":false}]", fields.get("values"));
    binary(() -> pdf.ocr(FILE, new PdfOcrOptions().setLanguage("eng").setRecognitionQuality("high"), p));
    binary(() -> pdf.pdfA(FILE, 2, false, p));
    binary(() -> pdf.flatten(FILE, "forms", false, p));
    binary(() -> pdf.repair(FILE, false, p));
    binary(() -> pdf.watermark(FILE, new PdfWatermarkOptions().setText("Issued").setOpacity(50), p));
    assertEquals("Issued", fields.get("text"));
    binary(() -> pdf.watermark(FILE, new PdfWatermarkOptions().setImage(FILE), p));
    assertEquals("first", fields.get("image"));
    assertFalse(fields.containsKey("text"));
    binary(() -> pdf.crop(FILE, new PdfBox(10, 20, 900, 950), "1", false, p));
    assertEquals("10,20,900,950", url.queryParameter("cropBox"));
    binary(() -> pdf.redact(FILE, List.of(new PdfRedactionBox(1, 10, 20, 900, 950)), false, p));
    assertEquals(1, mapper.readTree(fields.get("boxes")).get(0).get("page").asInt());
    var resized = binary(() -> pdf.resize(FILE, new PdfResizeOptions().setPageSize("custom")
        .setWidthMm(150.5).setHeightMm(200.0), p));
    assertNull(resized.firstPage());
    assertEquals("req-header", resized.requestId());
    assertArrayEquals("binary".getBytes(StandardCharsets.UTF_8), resized.pdf());
    String preview = "{\"pdf\":\"QQ==\",\"firstPage\":\"Qg==\",\"pageCount\":3,\"previewPageNumber\":2}";
    var numbered = call(() -> pdf.pageNumbers(FILE,
        new PdfPageNumbersOptions().setPreview(true).setRanges("2-3"), p), preview);
    assertEquals("true", url.queryParameter("preview"));
    assertEquals(2, numbered.previewPageNumber());
    assertArrayEquals(new byte[]{65}, numbered.pdf());
    assertArrayEquals(new byte[]{66}, numbered.firstPage());
    assertEquals("req-json", numbered.requestId());
    var layout = new PdfLayout().setPreview(true).setPassword(KEY).setPaperSize("Letter");
    call(() -> pdf.docxToPdf(FILE, new DocxPdfOptions().setRenderHeaders(false), layout, p), preview);
    assertEquals("false", url.queryParameter("renderHeaders"));
    call(() -> pdf.xlsxToPdf(FILE, new XlsxPdfOptions().setPaperSize("A4"), layout, p), preview);
    assertEquals("A4", url.queryParameter("paperSize"));
    var options = mapper.readTree(fields.get("pdf"));
    assertEquals("Letter", options.get("paperSize").asText());
    assertEquals(KEY, options.get("password").asText());
    call(() -> pdf.pptxToPdf(FILE, null, layout, p), preview);
    call(() -> pdf.htmlToPdf(new HtmlPdfInput().setHtml("<h1>Inventory</h1>").setLayout(layout), p), preview);
    assertEquals("true", fields.get("preview"));
    assertEquals("\"" + KEY + "\"", fields.get("password"));
    call(() -> pdf.websiteToPdf(new WebsitePdfInput().setUrl(SITE).setLayout(layout)
        .setCapture(new PdfCaptureSelection().setMode("viewport")), p), preview);
    assertEquals("{\"mode\":\"viewport\"}", fields.get("capture"));
    call(() -> pdf.imageToPdf(new ImagePdfInput().setImageId(ID).setLayout(layout)
        .setTransform(new TransformSpec().setWidth(200)), p), preview);
    assertEquals("{\"width\":200}", fields.get("transform"));
  }

  @Test
  void kindsMatchContract() throws Exception {
    checkKinds("CreditQuoteInputDto", QuoteKinds.class);
    checkKinds("ToolArtifactResponseDto", ArtifactKinds.class);
  }

  private void checkKinds(String schema, Class<?> constants) throws Exception {
    Set<String> expected = new HashSet<>();
    spec.at("/components/schemas/" + schema + "/properties/kind/enum")
        .forEach(value -> expected.add(value.asText()));
    Set<String> actual = new HashSet<>();
    for (var field : constants.getFields()) actual.add((String) field.get(null));
    assertEquals(expected, actual);
  }

  @Test
  void invalidInputsFailBeforeTransport() {
    assertThrows(IllegalArgumentException.class, () -> sdk.images.get(".."));
    assertThrows(IllegalArgumentException.class, () -> sdk.images.upload(FILE.data(), "file\r\nx", null));
    assertThrows(IllegalArgumentException.class, () -> sdk.pdf.imageToPdf(new ImagePdfInput()
        .setImageId(ID).setUrl(SITE)));
    assertThrows(IllegalArgumentException.class, () -> sdk.pdf.imageToPdf(new ImagePdfInput()
        .setImageId(ID).setTransform(new TransformSpec().setQuality(90))));
    assertThrows(IllegalArgumentException.class, () -> sdk.pdf.resize(FILE, new PdfResizeOptions().setPageSize("custom")));
    assertThrows(IllegalArgumentException.class, () -> sdk.pdf.watermark(FILE, new PdfWatermarkOptions().setImage(FILE).setText("Stamp")));
    assertThrows(IllegalArgumentException.class, () -> sdk.conversions.website(SITE, new ProcessingOptions(KEY, null), null));
    assertThrows(IllegalArgumentException.class, () -> sdk.artifacts.save(FILE,
        new ArtifactSaveInput(ArtifactKinds.PDF_PROTECT, "Protected.pdf", "application/pdf", null, null)));
    assertThrows(IllegalArgumentException.class, () -> new Imazeo(Options.builder().apiKey("test")
        .httpClient(HttpClient.newBuilder().followRedirects(HttpClient.Redirect.ALWAYS).build()).build()));
    assertEquals(0, server.getRequestCount());
  }

  @Test
  void malformedPreviewPreservesRequestId() {
    server.enqueue(new MockResponse().setHeader("Content-Type", "application/json")
        .setBody("{\"success\":true,\"data\":{\"pdf\":\"?\"},\"meta\":{\"requestId\":\"req-json\"}}"));
    NetworkError error = assertThrows(NetworkError.class, () -> sdk.pdf.repair(FILE, true));
    assertEquals("req-json", error.getRequestId());
  }
}
