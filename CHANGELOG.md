# Changelog

<!-- markdownlint-disable MD024 -->

All notable changes to this project will be documented in this file.

The format is based on **[Keep a Changelog](https://keepachangelog.com/en/1.1.0/)**
and this project adheres to **[Semantic Versioning](https://semver.org/spec/v2.0.0.html)**.

---

## [Unreleased]

---

## [2.0.0] - 2026-12-28

### Changed

- Modernize the application.
- Update to Java 25 and add the Maven Wrapper.

### Security

- Replace obsolete and vulnerable dependencies.

---

## [1.0.0]

### Added

- Original version

---

## Notes on versioning and releases

- We use **SemVer**:
  - **MAJOR** - breaking changes
  - **MINOR** - backward-compatible additions
  - **PATCH** - fixes, documentation, tooling
- Release tags follow the pattern `vX.Y.Z`.
- Keep the version in `pom.xml` synchronized with release tags.

## Release Procedure (Required)

Follow these steps when preparing a release.
Replace X.Y.Z with the release version.

### Task A. Install Java and Kafka (One-Time Setup)

**Windows users**: work in **WSL**.

Java 25 and a local Kafka installation are required.

Follow [Install Kafka](https://applied-python.github.io/kafka/install-kafka/).
Optional: remove older versions and update terminal to new Java as desired.
The commands below are for WSL and Linux.
On macOS, follow the macOS steps in Install Kafka.

```shell
sudo apt update
sudo apt install -y openjdk-25-jdk

# The following are examples if cleaning out old versions is desired:

# sudo apt purge 'openjdk-17-*' 'openjdk-21-*'
# sudo apt autoremove

# echo 'export JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64' >> ~/.bashrc
# echo 'export PATH="$JAVA_HOME/bin:$PATH"' >> ~/.bashrc
# source ~/.bashrc
# java -version
```

Verify Java in a terminal in the root project folder
if Windows, use **WSL** terminal:

```shell
java -version
./mvnw -version
```

Both should report Java 25.

### Task B. Create the Maven Wrapper (first time in a project)

Skip this task if the project already has `mvnw`, `mvnw.cmd`, and `.mvn/`.

Windows users use a **WSL** terminal.
Open the terminal in the root project folder (the folder with `pom.xml`).

#### B.1 Install Maven Temporarily

If Windows, use **WSL** terminal:

```shell
sudo apt update
sudo apt install -y maven # if mac use `brew install maven`
mvn org.apache.maven.plugins:maven-wrapper-plugin:3.3.4:wrapper -Dmaven=3.9.16
```

#### B.2 Remove the Temporary Maven

WSL and Linux (also removes the Java 21 that Maven brought with it).
Before typing `Y`, check that no `openjdk-25` package is listed.

```shell
sudo apt purge maven 'openjdk-21-*' 'default-j*'
sudo apt autoremove
```

macOS:

```shell
brew uninstall maven
brew autoremove
```

#### B.3 Verify and Add to Git

All systems:

```shell
hash -r
./mvnw -version
git add mvnw mvnw.cmd .mvn
git update-index --chmod=+x mvnw
```

`./mvnw -version` should show Maven and Java versions.

#### Optional: To Update a Maven Wrapper Version

Maven does not need to be installed for this.
Replace the version number, then run:

```shell
./mvnw wrapper:wrapper -Dmaven=3.9.16
./mvnw -version
git add mvnw mvnw.cmd .mvn
```

### Task C. Start Kafka

Windows: Use **WSL** terminal.
Open a terminal named `kafka`:

```shell
cd ~/kafka
bin/kafka-server-start.sh config/server.properties
```

Keep this terminal open while Kafka runs.

### Task 1. Update Release Metadata

1.1. `CHANGELOG.md`: add version section and move unreleased entries.
1.2. `pom.xml`: update the project version.
1.3. `CITATION.cff`: update the version and date released.

### Task 2. Set Up and Validate

Recommended on Windows. Keep tools updated and check Markdown (requires extra tooling).

```shell
git update-git-for-windows
uv self update
uvx pup-clean@latest
uvx pup-clean@latest --delete
npx markdownlint-cli2 --fix
```

Required. Update GitHub Actions and
pin all action references to specific vx.y.z SHAs.
Then audit the resulting GitHub configuration
for security findings.
Informational/ignored and some suppressed are fine.

```shell
uvx gha-tools@latest autoupdate --pin=all -s specific --write .github/workflows
uvx zizmor@latest .github/
```

Required. Build and test the Java project.
On Windows, use a **WSL** terminal.

```shell
./mvnw clean verify
```

Always last. Get situated for release.
If Mac/linux, use `bash sit.sh`.

```shell
./sit.ps1
uvx cffconvert --validate
```

Preview documentation site. Click the provided web address <http://localhost:8000>.
Hit CTRL+c to quit.

```shell
uv run python -m zensical serve
```

### Task 3. Commit, Push, and Tag

```shell
git add -A
git commit -m "Prepare X.Y.Z"
git push -u origin main
```

The GitHub Actions runs must succeed before tagging.

```shell
git tag vX.Y.Z -m "X.Y.Z"
git push origin vX.Y.Z
```

### Task 4. Verify Release

Verify that the tag and any associated GitHub Release are available.

## Only As Needed (Delete a Tag)

Use only to correct an erroneous tag, not to retry a failed workflow.
Do not reuse published release versions.

```shell
git tag -d vX.Y.Z
git push origin :refs/tags/vX.Y.Z
```

## Links

[Unreleased]: https://github.com/denisecase/kafka-case/compare/v2.0.0...main
[2.0.0]: https://github.com/denisecase/kafka-case/releases/tag/v2.0.0

<!-- markdownlint-enable MD024 -->
