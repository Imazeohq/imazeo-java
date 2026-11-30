# OpenAPI snapshot

This SDK ships a handwritten public API. When refreshing contracts:

1. Review the API v1 project-key operations from the release contract
2. Store the project-key snapshot as `backend.json` and update the review date and SHA-256 in `contract-meta.json` using UTF-8 with LF line endings
3. Diff models against resources; adjust handwritten types as needed
4. Run `mvn test`
