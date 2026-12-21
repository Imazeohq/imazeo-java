"""Check the built JAR, Javadoc and Java examples without running API calls."""
import os
from pathlib import Path
import re
import subprocess
import sys
from tempfile import TemporaryDirectory
import xml.etree.ElementTree as ET
from zipfile import ZipFile

ROOT = Path(__file__).resolve().parents[1]
pom = ET.parse(ROOT / "pom.xml").getroot()
version = pom.findtext("{*}version")
jackson = pom.findtext("{*}properties/{*}jackson.version")
archive = Path(sys.argv[1]).resolve() if len(sys.argv) > 1 else ROOT / "target" / f"imazeo-{version}.jar"
repo = Path(os.environ.get("MAVEN_REPO_LOCAL", Path.home() / ".m2" / "repository"))
deps = []
for artifact in ("jackson-annotations", "jackson-core", "jackson-databind"):
    jar = repo / "com/fasterxml/jackson/core" / artifact / jackson / f"{artifact}-{jackson}.jar"
    if not jar.is_file():
        raise FileNotFoundError(f"Missing {jar}. Check MAVEN_REPO_LOCAL and the Maven build.")
    deps.append(str(jar))


def tool(name):
    if "JAVA_HOME" in os.environ:
        return str(Path(os.environ["JAVA_HOME"]) / "bin" / (name + (".exe" if os.name == "nt" else "")))
    return name


with ZipFile(archive) as sdk:
    sdk.getinfo("com/imazeo/Imazeo.class")
    for name in ("README.md", "GUIDE.md", "CHANGELOG.md", "LICENSE",
                 "openapi/backend.json", "openapi/contract-meta.json"):
        if sdk.read(f"META-INF/imazeo/{name}") != (ROOT / name).read_bytes():
            raise ValueError(f"Stale archive content in {name}")

with TemporaryDirectory(dir=ROOT / "target") as directory:
    work = Path(directory)
    compiled = work / "compiled"
    compiled.mkdir()
    command = [tool("javac"), "--release", "17", "-encoding", "UTF-8", "-proc:none",
               "-classpath", os.pathsep.join([str(archive), *deps]), "-d", str(compiled)]
    examples = sorted((ROOT / "examples").glob("*.java"))
    if not examples:
        raise ValueError("No example programs found")
    subprocess.run([*command, *map(str, examples)], check=True)
    count = 0
    for doc in sorted([*ROOT.glob("*.md"), *ROOT.glob("openapi/*.md")]):
        programs = re.findall(r"^```java\n(.*?)^```", doc.read_text(encoding="utf-8"),
                              re.MULTILINE | re.DOTALL)
        if doc.parent == ROOT and doc.name in ("README.md", "GUIDE.md") and not programs:
            raise ValueError(f"No Java programs found in {doc}")
        for source in programs:
            name = re.search(r"public (?:final )?class (\w+)", source)
            if not name:
                raise ValueError(f"Expected a complete Java program in {doc.name}")
            path = work / f"{name.group(1)}.java"
            path.write_text(source, encoding="utf-8")
            subprocess.run([*command, str(path)], check=True)
            count += 1
    print(f"Compiled {len(examples)} example files and {count} Markdown programs against {archive.name}")
    subprocess.run([tool("javadoc"), "-quiet", "-encoding", "UTF-8", "-Xdoclint:all,-missing",
                    "--release", "17", "-notimestamp", "-classpath", os.pathsep.join(deps),
                    "-sourcepath", str(ROOT / "src/main/java"), "-subpackages", "com.imazeo",
                    "-d", str(work / "docs")], check=True)
    if not (work / "docs/com/imazeo/Imazeo.html").is_file():
        raise ValueError("Missing Imazeo class documentation")
    print("Javadoc generated and checked.")
