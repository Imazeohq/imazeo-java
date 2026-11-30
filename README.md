# imazeo (Java)

Official server-side Java SDK for Imazeo API v1. Transform images, work
with PDFs, render Office documents and public websites, generate QR codes and
barcodes, and manage saved outputs within an Imazeo project.

**Requires Java 17+.** [Maven Central](https://central.sonatype.com/artifact/com.imazeo/imazeo) · [API documentation](https://imazeo.com/docs/)

## Install

Maven:

```xml
<dependency>
  <groupId>com.imazeo</groupId>
  <artifactId>imazeo</artifactId>
  <version>1.1.1</version>
</dependency>
```

Gradle:

```groovy
implementation 'com.imazeo:imazeo:1.1.1'
```

Create a project API key in the [Imazeo customer portal](https://app.imazeo.com/)
and set `IMAZEO_API_KEY` in your server environment. The SDK connects to
`https://api.imazeo.com` and discovers the project for the key by default.

## Quick start

```java
import com.imazeo.Imazeo;
import com.imazeo.Options;
import com.imazeo.model.QrGenerateInput;
import java.nio.file.Files;
import java.nio.file.Path;

public class QuickStart {
    public static void main(String[] args) throws Exception {
        var client = new Imazeo(Options.builder()
            .apiKey(System.getenv("IMAZEO_API_KEY"))
            .build());
        var qr = client.qr.generate(new QrGenerateInput("https://imazeo.com")
            .setFormat("png")
            .setSize(256));
        Files.write(Path.of("qr.png"), qr.data());
    }
}
```

## API keys

Keep the project key in server-side configuration. The SDK sends it in
`X-API-Key` and refuses redirects by default to keep it on the configured origin.

## Resources

Available tools and limits depend on your project plan.

| Resource              | Methods                                                                                               |
| --------------------- | ----------------------------------------------------------------------------------------------------- |
| `client.context`      | `get()` → project/key environment                                                                     |
| `client.images`       | `upload`, `list` (`page`/`limit`/`q`), `get`, `delete`, `download`                                    |
| `client.transforms`   | `create`, `list`, `get`, `download` (`ifNoneMatch` → `notModified`), `delete`                         |
| `client.qr`           | `generate`                                                                                            |
| `client.barcodes`     | `generate`                                                                                            |
| `client.pdf`          | `info`, `render`, `merge`, `extract`                                                                  |
| `client.credits`      | Quote processing credits for an operation and measurable units                                        |
| `client.operations`   | Get status, look up by kind/key, and recover a temporary result                                       |
| `client.conversions`  | DOCX, XLSX, PPTX and website jobs: capabilities, submit, list, lookup, get, cancel, download and save |
| `client.dynamicCodes` | Capabilities, create, list, get, edit, scan analytics and CSV export                                  |
| `client.artifacts`    | Save preview bytes, list, get, download and delete private artifacts                                  |
| `client.outputs`      | List project outputs and retrieve counts by type                                                      |

### Upload + transform

```java
var image = client.images.upload(bytes, "photo.jpg", "image/jpeg");

var out = client.transforms.create(new TransformRequest()
    .setImageId(image.getId())
    .setMode("EPHEMERAL")
    .setTransform(new TransformSpec().setWidth(1200).setFormat("webp").setQuality(85)));
// out.data() → byte[]
```

### Remote URL transform

```java
var out = client.transforms.create(new TransformRequest()
    .setUrl("https://imazeo.com/examples/assets/field-notebook.png")
    .setTransform(new TransformSpec().setWidth(640).setFormat("jpeg")));
```

### PDF

```java
var info = client.pdf.info(pdfBytes);
var page = client.pdf.render(UploadSource.of(pdfBytes), new PdfRenderOptions().pages("1").format("png"));
var merged = client.pdf.merge(List.of(UploadSource.of(pdfA), UploadSource.of(pdfB)));
var extracted = client.pdf.extract(UploadSource.of(pdfBytes), new PdfExtractOptions().pages("1,2"));
```

## Errors

```java
import com.imazeo.error.ImazeoError;
import com.imazeo.error.RateLimitError;

try {
  client.images.get(id);
} catch (RateLimitError error) {
  System.err.println(error.getCode() + " " + error.getRequestId());
} catch (ImazeoError error) {
  System.err.println(error.getStatus() + " " + error.getCode() + " " + error.getMessage());
}
```

## Configuration

| Option       | Default                  | Notes                                  |
| ------------ | ------------------------ | -------------------------------------- |
| `apiKey`     | required                 | Secret key                             |
| `projectId`  | from context             | Path project                           |
| `baseUrl`    | `https://api.imazeo.com` | Origin only; `/v1` stripped if present |
| `apiVersion` | `v1`                     | Allowlisted                            |
| `timeoutMs`  | `60000`                  | PDF uses 120s; QR/barcode/context 30s  |
| `appName`    | —                        | Appended to User-Agent                 |
| `httpClient` | JDK client, no redirects | Tests / custom agents                  |

## API version

- **API** path version: `v1` (configured via `apiVersion`)

`Imazeo.apiCompatibility()` reports supported API versions.

## Integration guide

See the [integration guide](https://github.com/Imazeohq/imazeo-java/blob/main/GUIDE.md) for image processing, multi-page PDF
responses, conversion jobs, dynamic QR, pagination and output retention.

## Development

```bash
mvn test
mvn package
```

OpenAPI sync notes: [`openapi/README.md`](openapi/README.md).

## Barcode and PDF notes

Barcode generation requires `type` and string `content`. Optional `format` is
`png` or `svg` (default `png`); `includeText` defaults to `true`.
PDF merge uploads files in order as repeated multipart `file` parts.
Omit optional fields to use API defaults. Integer fields such as barcode scale
and image hue must be integers.

A reviewed API-key OpenAPI snapshot ships in this repo as
[`openapi/backend.json`](openapi/backend.json).

```java
client.barcodes.generate(new BarcodeGenerateInput("code128", "IMAZEO-2026").setFormat("svg").setIncludeText(false));
```

## License

MIT
