# SOBA Data Formats

This is a Java package for handling data frequently used in SOBA's operations.

It's published to GitHub Packages as `org.seattleoba:soba-dataformats`.

## Building

```sh
./gradlew check
```

This needs JDK 25. `check` migrates a fresh SQLite database at `/tmp/soba-test/sample.db` for
the JDBI tests. It then runs the tests, Spotless (google-java-format), Checkstyle
(`google_checks.xml`) and the JaCoCo gate of at least 90% line coverage.
`./gradlew spotlessApply` fixes the formatting.

## CI

[`ci.yml`](.github/workflows/ci.yml) runs on every pull request and on pushes to `main`. It
checks that the PR title and commit subjects follow Conventional Commits, then runs
`./gradlew check`. It doesn't publish anything.

## Releases

1. Set `version` in `gradle.properties` in a PR and merge it. Follow Semantic Versioning: a
   removed or changed public type, method or table name is a major version.
2. Tag the merge commit `v<version>` and push the tag.

[`release.yml`](.github/workflows/release.yml) then:
- checks that the tag matches the version and is on `main`;
- runs `./gradlew check`;
- publishes the library, with its sources and javadoc jars, to GitHub Packages;
- creates a GitHub release with the jars, `SHA256SUMS` and generated notes.

A version can't be republished with different contents. If a release fails, release the next
version instead of moving the tag. soba-data-lambda and soba-api-lambda pick up a release when
their `org.seattleoba:soba-dataformats` dependency is bumped.
