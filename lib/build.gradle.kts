// The soba-dataformats library. The build settings follow Helios's Java style guide: Java 25,
// JUnit, JaCoCo with at least 90% line coverage, google-java-format through Spotless, and
// Checkstyle with Google's checks.

plugins {
    `java-library`
    `maven-publish`
    jacoco
    checkstyle
    alias(libs.plugins.flyway)
    alias(libs.plugins.spotless)
}

val mockitoAgent = configurations.create("mockitoAgent")

dependencies {
    // Exported to consumers: on their compile classpath.
    api(libs.commons.math3)

    implementation(libs.guava)
    implementation(libs.jackson.annotations)
    implementation(libs.jackson.dataformat.csv)
    implementation(libs.sqlite.jdbc)
    implementation(libs.jdbi.core)
    implementation(libs.jdbi.sqlobject)

    // DynamoDB enhanced client
    implementation(platform(libs.aws.sdk.bom))
    implementation(libs.aws.sdk.dynamodb.enhanced)

    // Dependency injection
    implementation(libs.dagger)
    annotationProcessor(libs.javax.annotation.api)
    annotationProcessor(libs.dagger.compiler)

    testImplementation(platform(libs.junit.bom))
    testImplementation(libs.junit.jupiter)
    testRuntimeOnly(libs.junit.platform.launcher)
    testImplementation(libs.mockito.core)
    testImplementation(libs.mockito.junit.jupiter)
    mockitoAgent(libs.mockito.core) { isTransitive = false }
    // DynamoDB Local, for the DynamoDB store tests
    testImplementation(libs.dynamodb.local)
}

base {
    archivesName = "soba-dataformats"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
    withSourcesJar()
    withJavadocJar()
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release = 25
    options.compilerArgs.addAll(listOf("-Xlint:all", "-Xlint:-processing", "-Xlint:-serial"))
}

// Byte-for-byte reproducible jars, so the same source always gives the same artifact.
tasks.withType<AbstractArchiveTask>().configureEach {
    isPreserveFileTimestamps = false
    isReproducibleFileOrder = true
}

// The javadoc jar is published. The code isn't fully commented, so only malformed comments
// are reported.
tasks.javadoc {
    (options as StandardJavadocDocletOptions).addStringOption("Xdoclint:all,-missing", "-quiet")
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
    // Mockito as a Java agent instead of self-attaching (required on JDK 21 and later).
    jvmArgs("-javaagent:${mockitoAgent.asPath}")
    finalizedBy(tasks.jacocoTestReport)
}

jacoco {
    toolVersion = libs.versions.jacoco.get()
}

tasks.jacocoTestReport {
    reports {
        xml.required = true
        html.required = true
    }
}

// At least 90% line coverage.
tasks.jacocoTestCoverageVerification {
    dependsOn(tasks.jacocoTestReport)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                minimum = "0.90".toBigDecimal()
            }
        }
    }
}

tasks.check {
    dependsOn(tasks.jacocoTestCoverageVerification)
}

// Checkstyle with google_checks.xml, which ships inside the Checkstyle jar. Any warning fails
// the build.
checkstyle {
    val version = libs.versions.checkstyle.get()
    toolVersion = version
    config = resources.text.fromArchiveEntry(
        configurations.checkstyle.get().filter { it.name == "checkstyle-$version.jar" },
        "google_checks.xml",
    )
    maxWarnings = 0
}

// google-java-format, checked by spotlessCheck (part of `check`). `./gradlew spotlessApply`
// fixes the formatting.
spotless {
    java {
        target("src/**/*.java")
        googleJavaFormat(libs.versions.google.java.format.get())
    }
}

// The JDBI tests use this SQLite database. Each test run starts from a fresh one, migrated
// from src/main/resources/db/migration.
val testDatabase = file("/tmp/soba-test/sample.db")

flyway {
    url = "jdbc:sqlite:$testDatabase"
}

tasks.named("flywayMigrate") {
    doFirst {
        testDatabase.delete()
        testDatabase.parentFile.mkdirs()
    }
}

tasks.named<Test>("test") {
    dependsOn("flywayMigrate")
}

publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/kench/soba-dataformats")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }
    }
    publications {
        // org.seattleoba:soba-dataformats:<version from gradle.properties>
        register<MavenPublication>("gpr") {
            artifactId = "soba-dataformats"
            from(components["java"])
        }
    }
}
