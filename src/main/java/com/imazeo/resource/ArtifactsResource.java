package com.imazeo.resource;

import com.imazeo.Version;
import com.imazeo.http.*;
import com.imazeo.model.*;
import java.util.*;
import java.util.function.Supplier;

public final class ArtifactsResource extends ProjectResource {
  public ArtifactsResource(Transport http, Supplier<String> projectId) {
    super(http, projectId);
  }

  public Page<ToolArtifact> list(Map<String, String> query) {
    return page(new String[]{"tools", "artifacts"}, query, ToolArtifact[].class);
  }

  public ToolArtifact get(String id) {
    return json("GET", new String[]{"tools", "artifacts", id}, null, null, null, ToolArtifact.class);
  }

  public MessageResult delete(String id) {
    return json("DELETE", new String[]{"tools", "artifacts", id}, null, null, null, MessageResult.class);
  }

  public BinaryResult download(String id) {
    return binary(new String[]{"tools", "artifacts", id, "content"}, null);
  }

  public ToolArtifact save(UploadSource source, ArtifactSaveInput input) {
    return save(source, input, null);
  }

  /** Supply the verification password separately from the stored request snapshot. */
  public ToolArtifact save(UploadSource source, ArtifactSaveInput input, String password) {
    if (ArtifactKinds.PDF_PROTECT.equals(input.kind()) && (password == null || password.isBlank())) {
      throw new IllegalArgumentException("Saving a protected PDF requires its password");
    }
    if (password != null && !Set.of(ArtifactKinds.PDF_PROTECT, ArtifactKinds.PDF_HTML,
        ArtifactKinds.PDF_WEBSITE, ArtifactKinds.PDF_IMAGE, ArtifactKinds.PDF_DOCX,
        ArtifactKinds.PDF_XLSX, ArtifactKinds.PDF_PPTX).contains(input.kind())) {
      throw new IllegalArgumentException("Only protected or generated PDFs accept a password");
    }
    var form = MultipartBody.builder()
        .addField("kind", input.kind())
        .addField("displayName", input.displayName())
        .addField("contentType", input.contentType());
    if (input.requestSnapshot() != null) {
      form.addField("requestSnapshot", encodeField(input.requestSnapshot()));
    }
    if (input.sourceImageId() != null) form.addField("sourceImageId", input.sourceImageId());
    if (password != null) form.addField("password", password);
    form.addFile("file", source.data(), source.filename() != null ? source.filename() : "output.bin",
        input.contentType());
    return http.requestMultipartJson("POST", url(new String[]{"tools", "artifacts"}, null),
        form.build(), source.data().length, ToolArtifact.class, Version.DEFAULT_TIMEOUT_MS).data();
  }
}
