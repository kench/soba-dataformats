# AGENTS.md

soba-dataformats is the Java library (Java 25, in `lib/`) for the data SOBA uses in its
operations: the models, the Bevy CSV parser, the JDBI (SQLite) and DynamoDB stores, the Flyway
migrations and the Dagger module. soba-data-lambda and soba-api-lambda use it from GitHub
Packages as `org.seattleoba:soba-dataformats`.

## Check your work

```sh
./gradlew check     # needs JDK 25
```

`check` migrates a fresh SQLite database at `/tmp/soba-test/sample.db` for the JDBI tests, then
runs Spotless (google-java-format), Checkstyle (`google_checks.xml`, no warnings
allowed), the tests and the JaCoCo gate of at least 90% line coverage. `./gradlew spotlessApply`
fixes the formatting.

## Rules

- Conventional Commits for commits and PR titles; squash merges.
- Java: Google Java Style, current stable Gradle, JUnit, JaCoCo and Mockito.
- Releases: see `README.md`. The version is in `gradle.properties`; a release is the tag
  `v<version>` on `main`, which `release.yml` publishes. Ask the owner before pushing tags or
  changing repository settings; an OK for a release covers that one tag. Tag the release PR's
  merge commit on `origin/main` only after checking that its version matches the tag, CI passed
  on it, and the tag doesn't exist yet. Then push only that tag and watch the workflow. Never
  move a tag.
- Every dependency and plugin version is in `gradle/libs.versions.toml`.
