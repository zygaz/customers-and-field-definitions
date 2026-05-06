plugins {
    java
}

group = "piano.homework"
version = "0.0.1-SNAPSHOT"
description = "domain"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {}

tasks.withType<Test> {
    useJUnitPlatform()
}
