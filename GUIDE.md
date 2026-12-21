# Imazeo Java integration guide

This guide describes the Java SDK in the same source tree or JAR. For a published version, use the matching Git tag and [Javadoc](https://javadoc.io/doc/com.imazeo/imazeo). See [installation](README.md#install) and the [API reference](https://imazeo.com/docs/api-reference/) for setup and endpoint limits.

## Run an example

Set `IMAZEO_API_KEY` in your server environment. Copy an example into a Java 17 project with the matching SDK dependency, or use the repository sources and Maven dependencies in your IDE. Run the program’s `main` method. These examples make API calls and can consume credits. Move any existing output files before running them.

| Program | Arguments and output |
| --- | --- |
| [QrExample](examples/QrExample.java) | Write `qr.png` linking to the Imazeo docs. |
| [UploadTransformExample](examples/UploadTransformExample.java) | Pass the path to a JPEG, PNG or WebP. The original stays in the project. The ephemeral transform writes `out.webp`. |
| [PdfPagesExample](examples/PdfPagesExample.java) | Pass the path to the [two-page delivery note](https://imazeo.com/examples/assets/delivery-note.pdf) or a PDF of your own. Write `numbered.pdf` and, when available, `preview.png`. |
| [HtmlReportExample](examples/HtmlReportExample.java) | Render an embedded HTML table and CSS into `inventory.pdf`. |

## Authentication and transport

- Reuse an `Imazeo` client for the same project key. The SDK sends `X-API-Key` to `https://api.imazeo.com`. Supply `Options.builder().projectId(...)` only if you know the key’s project. Otherwise the first project request resolves and caches it. `client.context.get()` returns the project and key IDs.
- `Imazeo.version()` identifies the SDK. `Imazeo.apiCompatibility()` identifies the supported API prefix, `v1`.
- Calls are synchronous. The general timeout defaults to 60 seconds. Lightweight calls use 30 seconds. PDF tools and direct HTML capture use 120 seconds. `timeoutMs` controls requests that use the general timeout.
- The default HTTP client refuses redirects. When injecting a JDK `HttpClient`, configure `HttpClient.Redirect.NEVER` to protect the key.
- Files and responses are buffered. `UploadSource.of(bytes, filename, contentType)` supplies file metadata. The SDK handles multipart boundaries and upload length headers where required.

## Credit quotes and recovery

Use `QuoteKinds` for the operation names. Request one unit except for `pdf.render`, where units equal the number of selected pages. Use `setRemote(true)` for image URL input to `image.transform` or `image.to-pdf`. Check `getCredits()` and `getExpiresAt()` before submitting.

`ProcessingOptions` takes the **idempotency key first and quote ID second**. The SDK sends them as `Idempotency-Key` and `X-Quote-ID`. Retain the key with the submitted work. Use a fresh key when inputs change. The SDK does not retry mutations automatically.

For interrupted processing, check `getReplayEnabled()` on the quote. If replay is enabled, call `operations.lookup` with a `ProcessingLookupInput` containing the original kind and key. Use `operations.get` to inspect state, result availability and expiry. `operations.result` returns either `BinaryResult` or a Jackson `JsonNode` containing the unwrapped result data.

## Images and codes

| Task | How to call it |
| --- | --- |
| Manage originals | `images.upload` returns an image record. Use `getId()` with `images.get`, `download` or `delete`. Filter `images.list` by filename prefix through `PageParams`. |
| Transform | Set exactly one of `TransformRequest.setImageId` or `setUrl`. Use mode `EPHEMERAL` for bytes without a stored transformation. |
| Reuse cached bytes | Pass the previous ETag as the second argument to `transforms.download`. If `notModified()` is true, reuse your cached bytes. |
| Generate static codes | Supply QR content or a barcode type and content. Both support PNG and SVG. |
| Create editable QR codes | Check `dynamicCodes.capabilities`. Supply a name, destination and UUIDv4 to `dynamicCodes.create`. Encode the returned redirect URL in the QR. |
| Edit and measure | Use the current revision as `expectedRevision` and a fresh UUIDv4 for `dynamicCodes.update`. Saved QR options must encode the code’s redirect URL. Keep `analytics` results and `exportAnalytics` CSV data private. |

## PDF tools

Use `UploadSource` for single-document inputs. Page numbers start at 1. For rendering or extraction, select `pages` or a `rangeStart` and `rangeEnd` pair. Rendering defaults to page one and also accepts `all(true)`.

For one rendered page read `result.binary().data()` when `result.isBinary()` is true. For multiple pages, iterate over `result.pages()` and decode each image with `Base64.getDecoder().decode(page.getData())`.

| Goal | Methods on `client.pdf` | Controls and results |
| --- | --- | --- |
| Inspect | `info`, `metadataSource`, `formFieldsSource` | Dimensions, rotation, optional inspection details, current metadata and editable controls. |
| Rearrange | `merge`, `extract`, `thumbnails`, `organize` | Supply files in order. Each `PdfPageEdit` selects a page, rotation of 0, 90, 180 or 270 degrees, and one-based source. A thumbnail can be null. |
| Split | `split` | Pass null for individual pages or grouped ranges such as `1-3,5`. Each part contains start and end page numbers and decoded PDF bytes. |
| Extract content | `text`, `images` | Decode text with `StandardCharsets.UTF_8`. Each image includes its page, dimensions and PNG bytes. |
| Edit fields | `metadata`, `formFields` | Omit unchanged metadata fields. Pass an empty string to clear one. Send only editable form changes using strings, booleans or lists of export values. Use null to clear a single dropdown or list choice. |
| Optimize | `compress`, `flatten`, `repair` | Choose `lossless`, `balanced` or `strong` compression. Flatten `forms`, `annotations` or `both`. |
| Recognize text or archive | `ocr`, `pdfA` | OCR accepts `eng`, `spa` or `fra` with `standard` or `high` quality. Choose PDF/A part 1, 2 or 3. |
| Add marks | `watermark`, `pageNumbers` | Supply text or an image. Opacity is a percentage from 1 to 100. Numbering supports `number`, `page` and `page-of-total`. |
| Change dimensions | `cropSource`, `crop`, `resize` | Resize to `A4` or `Letter` with optional orientation, or `custom` with width and height in millimeters. Scaling accepts `fit`, `fill` or `stretch`. |
| Redact | `redactSource`, `redact` | Inspect the source PNG, submit page-specific boxes and review the exported PDF. |
| Manage passwords | `protect`, `unlock` | Passwords travel in multipart fields. Restricted PDFs require the owner password for unlocking. |

Crop and redaction boxes use integer edges in thousandths of the displayed page, measured from the upper left. Cropping changes the visible area. Use redaction to remove sensitive content.

### Preview an edit

Metadata, forms, OCR, PDF/A, flattening, repair, watermarks, page numbering, cropping, resizing and redaction support previews. `PdfDocumentResult.pdf()` holds the complete PDF in either mode. Save those bytes to avoid a second export. A preview includes `pageCount()` and can include a PNG in `firstPage()`. Check `previewPageNumber()` when present.

```java
import com.imazeo.Imazeo;
import com.imazeo.Options;
import com.imazeo.model.PdfPageNumbersOptions;
import com.imazeo.model.UploadSource;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PreviewPages {
  public static void main(String[] args) throws Exception {
    String key = System.getenv("IMAZEO_API_KEY");
    if (key == null || key.isBlank()) {
      throw new IllegalStateException("Set IMAZEO_API_KEY in the server environment.");
    }
    Imazeo client = new Imazeo(Options.builder().apiKey(key).build());
    var source = UploadSource.of(Files.readAllBytes(Path.of("delivery-note.pdf")));
    var result = client.pdf.pageNumbers(source, new PdfPageNumbersOptions()
        .setPosition("bottom-center").setNumberFormat("page-of-total").setPreview(true));
    System.out.printf("%d pages, %d PDF bytes, %d preview bytes%n",
        result.pageCount(), result.pdf().length,
        result.firstPage() == null ? 0 : result.firstPage().length);
  }
}
```

## Direct conversions

| Input | Method | Controls |
| --- | --- | --- |
| Office document | `pdf.docxToPdf`, `pdf.xlsxToPdf`, `pdf.pptxToPdf` | Pass a file, matching source options and a separate `PdfLayout`. Spreadsheet paper settings are independent of the output paper size. |
| HTML and CSS | `pdf.htmlToPdf` or `conversions.captureHtml` | Embed assets directly. Scripts and external network and file access are blocked. HTML capture returns image bytes. |
| Website | `pdf.websiteToPdf` | Provide a public URL. Use `setCapture` for viewport, full page, element or clip selection. |
| Image | `pdf.imageToPdf` | Provide a stored image ID or a public URL. Omit image format, quality and storage mode. |

Direct PDF conversions return `PdfDocumentResult` in one request. Use `PdfLayout` for paper size, orientation, margins in millimeters, password and preview. For HTML, website and image inputs, supply it through `setLayout`.

## Asynchronous image conversions

Check `conversions.capabilities()` for engine availability and limits. Submit Office files through `docx`, `xlsx` or `pptx` with the corresponding `DOCX_RENDER`, `XLSX_RENDER` or `PPTX_RENDER` quote. Use `website` with `WEBSITE_CAPTURE` for a public page. All four submissions require a matching quote ID and idempotency key.

```java
import com.imazeo.Imazeo;
import com.imazeo.Options;
import com.imazeo.model.CreditQuoteInput;
import com.imazeo.model.ProcessingOptions;
import com.imazeo.model.QuoteKinds;
import com.imazeo.model.WebsiteOptions;
import java.util.UUID;

public final class CaptureWebsite {
  public static void main(String[] args) {
    String key = System.getenv("IMAZEO_API_KEY");
    if (key == null || key.isBlank()) {
      throw new IllegalStateException("Set IMAZEO_API_KEY in the server environment.");
    }
    Imazeo client = new Imazeo(Options.builder().apiKey(key).build());
    var quote = client.credits.quote(
        new CreditQuoteInput().setKind(QuoteKinds.WEBSITE_CAPTURE).setUnits(1));
    String jobKey = UUID.randomUUID().toString();
    var job = client.conversions.website("https://imazeo.com/",
        new ProcessingOptions(jobKey, quote.getId()),
        new WebsiteOptions().setMode("viewport").setWidth(1440).setHeight(900).setFormat("png"));
    System.out.println(job.getId() + " " + job.getStatus());
  }
}
```

Recover interrupted submissions with `conversions.lookup(jobKey)`. Poll `conversions.get(jobId)` with bounded backoff until `completed`, `failed` or `cancelled`. Use `cancel` to request cancellation. For completed jobs, call `download` for bytes or `save` to retain an artifact before expiry.

## Storage, pagination and errors

- Image, transform, dynamic code, output and artifact lists return `Page<T>` with `items()`, `page()`, `limit()`, `total()`, `pages()` and `requestId()`. Request each page explicitly. `conversions.list(engine)` returns a list of jobs.
- Use `outputs.summary("generated")` and `outputs.list(Map.of("scope", "generated"))` for generated files.
- Pass `UploadSource` and `ArtifactSaveInput` to `artifacts.save`. Use the exact media type and kind. Save split PDFs individually as `PDF_SPLIT`, extracted PNGs as `PDF_IMAGES` and text as `PDF_TEXT` with `text/plain`. For `PDF_PROTECT` and password-protected generated PDFs, supply the password as the third argument. Keep passwords and document contents out of `requestSnapshot`.
- Catch `ImazeoError` to inspect the HTTP status, code and request ID. Network failures may lack a status. Correct validation, permission or credit issues before resubmitting. See [API errors](https://imazeo.com/docs/errors/).
