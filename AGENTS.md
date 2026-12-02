# AGENTS.md

soba-dataformats is the Java library (Java 25, in `lib/`) for the data SOBA uses in its
operations: the models, the Bevy CSV parser, the JDBI (SQLite) and DynamoDB stores, the Flyway
migrations and the Dagger module. soba-data-lambda and soba-api-lambda use it from GitHub
Packages as `org.seattleoba:soba-dataformats`.

## Check your work

```sh
mkdir -p /tmp/soba-test && ./gradlew flywayMigrate   # the JDBI tests use /tmp/soba-test/sample.db
./gradlew check                                       # needs JDK 25
```

`check` runs Spotless (google-java-format), Checkstyle (`google_checks.xml`, no warnings
allowed), the tests and the JaCoCo gate of at least 90% line coverage. `./gradlew spotlessApply`
fixes the formatting.

## Rules

- Conventional Commits for commits and PR titles; squash merges.
- Java: Google Java Style, current stable Gradle, JUnit, JaCoCo and Mockito.
- Every dependency and plugin version is in `gradle/libs.versions.toml`.
