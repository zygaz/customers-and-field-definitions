plugins {
    java
}

group = "piano.homework"
version = "0.0.1-SNAPSHOT"
description = "application"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation(project(":domain"))
    testImplementation("org.mockito:mockito-core:5.23.0")
    testImplementation("org.mockito:mockito-junit-jupiter:5.23.0")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
