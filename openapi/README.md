# Project API contract

[backend.json](backend.json) contains the context and project routes that accept `X-API-Key` and their referenced schemas. [contract-meta.json](contract-meta.json) records the SDK version, review date and SHA-256 of the UTF-8 snapshot with LF line endings. Both files ship under `META-INF/imazeo/openapi` in the Java archive.

To refresh, run `node scripts/sync-contract.mjs` from the repository root with two arguments, the reviewed OpenAPI JSON path and the review date in `YYYY-MM-DD` format. The script retains the project key scheme, removes duplicate header declarations and excludes unrelated schemas.

Compare the changes with the backend validators, including required fields, query parameters, multipart encodings and response media types. Update the Java models, resources, [contract tests](../src/test/java/com/imazeo/ContractTest.java) and [integration guide](../GUIDE.md) together. Run [package verification](../RELEASE.md#verify-the-package) after each refresh.
