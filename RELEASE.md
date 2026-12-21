# Releasing Imazeo for Java

The [repository](https://github.com/Imazeohq/imazeo-java) publishes `com.imazeo:imazeo` to [Maven Central](https://central.sonatype.com/artifact/com.imazeo/imazeo). Choose a new SemVer for each release. Preserve all published versions and tags.

## Verify the package

Run these commands at the repository root with JDK 17, Maven and Python 3. Use `python3` where that is the interpreter name.

```sh
python scripts/check-release.py
mvn --batch-mode verify
python scripts/check-package.py
```

Tests use simulated HTTP responses. The package check compares the bundled files with the source, compiles public Java examples against the JAR and generates Javadoc with structural checks. It does not execute the example programs. If Maven uses a custom local repository, supply its location through `MAVEN_REPO_LOCAL` for the package check.

## Create an approved release

Configure the GitHub Actions secrets `CENTRAL_USERNAME` and `CENTRAL_PASSWORD` with the Central publishing token credentials. Use `GPG_PRIVATE_KEY` and `GPG_PASSPHRASE` for signing. Keep all credentials out of files and logs.

Start on a clean, up-to-date `main` checkout with an upstream and reviewed changes committed. Authenticate for Git push and GitHub Releases. Node.js and the locked release-it dependencies are used only for release automation.

```powershell
npm ci
$env:RELEASE_MODE = "true"
npm run release
```

The release script checks the branch and runs package verification. Select the version and review the prompts. The bump hook synchronizes `package.json`, `pom.xml`, `Version.java` and `openapi/contract-meta.json`. Confirm the release commit, version tag and push only after reviewing them.

The version tag triggers **Publish Maven Central**. The workflow validates metadata, builds and checks the package, then deploys the signed binary, source and Javadoc artifacts with the `central-publish` profile. Manual workflow dispatch can also deploy. Use it only for an approved release.

## Confirm publication and Javadoc

1. Verify the published version and its binary, sources and Javadoc JARs in the [Central repository](https://repo.maven.apache.org/maven2/com/imazeo/imazeo/). Update the installation versions and [changelog](CHANGELOG.md) after publication.
2. Open the [hosted Imazeo class](https://javadoc.io/doc/com.imazeo/imazeo/latest/com/imazeo/Imazeo.html). Check the [Javadoc badge](https://javadoc.io/badge2/com.imazeo/imazeo/javadoc.svg) against the release.
3. If indexing lags, open [Javadoc.io versions](https://javadoc.io/versions/com.imazeo/imazeo), choose **Sync from Maven**, select the published version and choose **Upload selected**. Javadoc.io retrieves the public artifact from Central. Verify the version and class page again. The README badge and link update automatically once the hosted version is available.
