plugins {
    java
    id("org.springframework.boot") version "3.5.7"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "be.kdg.programmeren3"
version = "0.0.1-SNAPSHOT"
description = "tic_tac_toe"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-web")
    developmentOnly("org.springframework.boot:spring-boot-devtools")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.named<org.springframework.boot.gradle.tasks.bundling.BootBuildImage>("bootBuildImage") {
    imageName.set("helloworld:latest")
    builder.set("paketobuildpacks/builder:base")
    environment.set(mapOf("BP_JVM_VERSION" to "17"))
}
tasks.withType<Test> {
    useJUnitPlatform()
}
