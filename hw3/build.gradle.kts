plugins {
    id("java")
    id("jacoco")
}

group = "org.example"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    testImplementation(platform("org.junit:junit-bom:5.10.0"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testImplementation("org.assertj:assertj-core:3.27.6")
    testImplementation("org.mockito:mockito-core:5.3.1")
    testImplementation("org.mockito:mockito-junit-jupiter:5.3.1")
}

tasks.test {
    useJUnitPlatform()

    testLogging.showStandardStreams = true

    ignoreFailures = true

    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)

    systemProperties = mapOf(
        "junit.jupiter.execution.parallel.enabled" to true,
        "junit.jupiter.execution.parallel.config.strategy" to "fixed",
        "junit.jupiter.execution.parallel.config.fixed.parallelism" to 3
    )

    forkEvery = 1
}


tasks.test {
    useJUnitPlatform()
}

tasks.named("jacocoTestReport", JacocoReport::class) {
    reports {
        html.required = true
    }
}