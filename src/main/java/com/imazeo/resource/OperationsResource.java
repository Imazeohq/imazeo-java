package com.imazeo.resource;

import com.imazeo.Version;
import com.imazeo.http.*;
import com.imazeo.model.*;
import java.util.*;
import java.util.function.Supplier;

public final class OperationsResource extends ProjectResource {
  public OperationsResource(Transport http, Supplier<String> projectId) {
    super(http, projectId);
  }

  public ProcessingStatus get(String id) {
    return json("GET", new String[]{"operations", id}, null, null, null, ProcessingStatus.class);
  }

  public ProcessingStatus lookup(ProcessingLookupInput input) {
    return json("POST", new String[]{"operations", "lookup"}, input, null, null, ProcessingStatus.class);
  }

  /** Returns a binary file or the JSON data for a structured result. */
  public Object result(String id) {
    String path = url(new String[]{"operations", id, "result"}, null);
    Object result = http.requestMedia("GET", path, null, Version.DEFAULT_TIMEOUT_MS, Map.of());
    return result instanceof JsonSuccess<?> json ? json.data() : result;
  }
}
