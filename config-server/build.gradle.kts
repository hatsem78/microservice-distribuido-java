import org.gradle.kotlin.dsl.implementation

plugins {
	java
	id("org.springframework.boot") version "4.1.0"
	id("io.spring.dependency-management") version "1.1.7"
}

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenCentral()
}

extra["springCloudVersion"] = "2025.1.2"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-actuator")
    // Keep ONLY the server library. REMOVE spring-cloud-starter-config
    implementation("org.springframework.cloud:spring-cloud-config-server")

    // 1. Spring Boot's starter manages the core SDK versions
    implementation("org.springframework.boot:spring-boot-starter-opentelemetry")

    // 2. Import the OpenTelemetry Instrumentation BOM to align alpha/instrumentation modules
    // Explicitly using the matching 2.28.0-alpha version directly
    implementation("io.opentelemetry.instrumentation:opentelemetry-logback-appender-1.0:2.28.0-alpha")

    // 3. Declare the appender WITHOUT a hardcoded version string
    implementation("io.opentelemetry.instrumentation:opentelemetry-logback-appender-1.0")

    testImplementation("org.springframework.boot:spring-boot-starter-actuator-test")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

dependencyManagement {
    imports {
        mavenBom("org.springframework.cloud:spring-cloud-dependencies:${property("springCloudVersion")}")
    }
}

tasks.withType<Test> {
    useJUnitPlatform()
}


tasks.jar {
    archiveBaseName.set("app")
}
