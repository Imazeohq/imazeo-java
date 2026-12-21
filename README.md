# Imazeo for Java

[![Maven Central](https://img.shields.io/maven-central/v/com.imazeo/imazeo)](https://central.sonatype.com/artifact/com.imazeo/imazeo)
[![Javadoc](https://javadoc.io/badge2/com.imazeo/imazeo/javadoc.svg)](https://javadoc.io/doc/com.imazeo/imazeo)
[![SDK verification](https://github.com/Imazeohq/imazeo-java/actions/workflows/ci.yml/badge.svg)](https://github.com/Imazeohq/imazeo-java/actions/workflows/ci.yml)
[![MIT license](https://img.shields.io/github/license/Imazeohq/imazeo-java)](https://github.com/Imazeohq/imazeo-java/blob/main/LICENSE)

Use the official Imazeo SDK in server-side Java applications to transform images, work with PDFs, render documents and websites, and generate QR codes and barcodes. The SDK requires Java 17 or later and uses the JDK HTTP client and Jackson.

[SDK documentation](https://imazeo.com/docs/sdks/) · [Integration guide](GUIDE.md) · [API reference](https://imazeo.com/docs/api-reference/) · [Examples](examples/) · [Release history](CHANGELOG.md)

## Install

Add the dependency to your Maven project.

```xml
<dependency>
  <groupId>com.imazeo</groupId>
  <artifactId>imazeo</artifactId>
  <version>1.1.2</version>
</dependency>
```

For Gradle with Kotlin DSL, use Maven Central and add the dependency to your build.

```kotlin
repositories {
    mavenCentral()
}

dependencies {
    implementation("com.imazeo:imazeo:1.1.2")
}
```

## Generate a QR code

Create a [project API key](https://app.imazeo.com/api-keys/) and provide it to your server as `IMAZEO_API_KEY`. Keep it out of source control, browsers and distributed applications.

Save the following as `QrExample.java` in your Java source directory. Run its `main` method in a directory without an existing `qr.png`. Generation uses project credits.

```java
import com.imazeo.Imazeo;
import com.imazeo.Options;
import com.imazeo.model.QrGenerateInput;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class QrExample {
  public static void main(String[] args) throws Exception {
    String key = System.getenv("IMAZEO_API_KEY");
    if (key == null || key.isBlank()) {
      throw new IllegalStateException("Set IMAZEO_API_KEY in the server environment.");
    }
    Imazeo client = new Imazeo(Options.builder().apiKey(key).build());
    Path output = Path.of("qr.png");
    if (Files.exists(output)) throw new IllegalStateException("Move qr.png before running this example.");

    var qr = client.qr.generate(
        new QrGenerateInput("https://imazeo.com/docs/").setFormat("png").setSize(384));
    Files.write(output, qr.data(), StandardOpenOption.CREATE_NEW);
    System.out.println("Saved " + output + " for request " + qr.requestId());
  }
}
```

Reuse the client for requests using the same project key. It resolves the project through `GET /v1/api-key/context` and caches its ID.

## Choose a workflow

| Task | Start with |
| --- | --- |
| Upload and resize an image | `images.upload` and `transforms.create` |
| Inspect, render or combine PDFs | `pdf.info`, `pdf.render` and `pdf.merge` |
| Render Office files or a public website as images | `conversions.capabilities` and `credits.quote` |
| Generate codes and manage editable destinations | `qr.generate`, `barcodes.generate` and `dynamicCodes.capabilities` |
| Recover interrupted processing | `operations.lookup` and `operations.result` |
| Retrieve stored outputs | `outputs.list` and `artifacts.download` |

The guide and example projects describe the source at their Git tag. Select the matching version in [Javadoc](https://javadoc.io/doc/com.imazeo/imazeo) for the methods available in your installed dependency.

## Troubleshooting

Catch `com.imazeo.error.ImazeoError`. Record `getStatus()`, `getCode()` and `getRequestId()` when available. Keep keys, passwords, document contents and private URLs out of logs. Check the status of interrupted work before resubmitting. See [API errors](https://imazeo.com/docs/errors/).

[MIT license](LICENSE)
