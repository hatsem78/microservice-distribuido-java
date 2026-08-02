plugins {
	java
	id("org.springframework.boot") version "4.1.0"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.ecomerce"
version = "0.0.1-SNAPSHOT"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(25)
	}
}

repositories {
	mavenCentral()
}

val mapstruct = "1.6.3"
extra["springCloudVersion"] = "2025.1.2"
val springVersion = "4.1.0"

dependencies {
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-webmvc")
    implementation("org.springframework.cloud:spring-cloud-starter-config")
    implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
    // Source: https://mvnrepository.com/artifact/org.apache.httpcomponents.client5/httpclient5
    implementation("org.springframework.boot:spring-boot-starter-actuator:${springVersion}")
    implementation("org.apache.httpcomponents.client5:httpclient5:5.6.2")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.springframework.boot:spring-boot-starter-amqp")
    compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")


    // MapStruct core annotations
    implementation("org.mapstruct:mapstruct:$mapstruct")

    // MapStruct annotation processor for code generation
    annotationProcessor("org.mapstruct:mapstruct-processor:$mapstruct")
    // 1. Spring Boot's starter manages the core SDK versions
    implementation("org.springframework.boot:spring-boot-starter-opentelemetry")

    // 2. Import the OpenTelemetry Instrumentation BOM to align alpha/instrumentation modules
    // Explicitly using the matching 2.28.0-alpha version directly
    implementation("io.opentelemetry.instrumentation:opentelemetry-logback-appender-1.0:2.28.0-alpha")

    runtimeOnly("com.mysql:mysql-connector-j")
    testImplementation("org.springframework.boot:spring-boot-starter-amqp-test")
    testImplementation("org.springframework.boot:spring-boot-starter-data-jpa-test")
    testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
    testCompileOnly("org.projectlombok:lombok")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
    testAnnotationProcessor("org.projectlombok:lombok")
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
    archiveBaseName.set(rootProject.name)
}
