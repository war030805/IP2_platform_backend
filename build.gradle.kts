plugins {
	java
	id("org.springframework.boot") version "3.5.7"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "be.kdg.platformbackend"
version = "0.0.1-SNAPSHOT"
description = "platform-backend"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(21)
	}
}

configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

repositories {
	mavenCentral()
}

dependencies 	{
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-web")
	compileOnly("org.projectlombok:lombok")
	developmentOnly("org.springframework.boot:spring-boot-devtools")
	annotationProcessor("org.projectlombok:lombok")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    implementation ("org.springframework.boot:spring-boot-starter-security")
    testImplementation ("org.springframework.security:spring-security-test")
    implementation ("org.springframework.boot:spring-boot-starter-oauth2-resource-server")

    implementation("org.postgresql:postgresql:42.7.3")

    implementation("org.jmolecules.integrations:jmolecules-starter-ddd:0.29.0")
    testImplementation("org.jmolecules.integrations:jmolecules-starter-test:0.29.0")

    implementation ("org.springframework.boot:spring-boot-starter-amqp")
    implementation("com.stripe:stripe-java:30.0.0")

    implementation("org.springframework.boot:spring-boot-starter-mail")
    implementation("org.springframework.boot:spring-boot-starter-thymeleaf")

    testImplementation ("org.springframework.boot:spring-boot-testcontainers")
    testImplementation ("org.testcontainers:postgresql")
    testImplementation ("org.testcontainers:junit-jupiter")
	testImplementation("org.testcontainers:rabbitmq")

}

tasks.withType<Test> {
	useJUnitPlatform()
}
