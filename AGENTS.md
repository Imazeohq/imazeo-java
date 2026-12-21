# Working on Imazeo for Java

This repository builds the independent `com.imazeo:imazeo` Maven artifact. Preserve Java 17 compatibility and the published coordinates. Restrict SDK methods to project API-key operations. Exclude customer and admin sessions.

- Review the contract, controllers and validators when changing a method. Preserve existing public overloads.
- Refresh the [contract snapshot](openapi/README.md) and exercise changed operations through [ContractTest](src/test/java/com/imazeo/ContractTest.java).
- Keep API keys, document contents and passwords out of URLs, logs and saved request snapshots. Use working public links and runnable examples.
- Run [package verification](RELEASE.md#verify-the-package). Keep the [guide](GUIDE.md) and examples synchronized with source changes. Record published versions in the [changelog](CHANGELOG.md).
- Obtain maintainer approval before tagging or publishing. Follow the [release procedure](RELEASE.md). Keep Central tokens and GPG private keys out of the repository.
