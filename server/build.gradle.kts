plugins {
    java
    id("io.quarkus")
    id("com.diffplug.spotless") version "8.12.0"
}

repositories {
    mavenCentral()
}

val quarkusPlatformGroupId: String by project
val quarkusPlatformArtifactId: String by project
val quarkusPlatformVersion: String by project

dependencies {
    implementation(enforcedPlatform("$quarkusPlatformGroupId:$quarkusPlatformArtifactId:$quarkusPlatformVersion"))
    implementation("io.quarkus:quarkus-rest-jackson")
    implementation("io.quarkus:quarkus-smallrye-health")
    implementation("io.quarkus:quarkus-jdbc-postgresql")
    implementation("io.quarkus:quarkus-arc")
    testImplementation("io.quarkus:quarkus-junit")
    testImplementation("io.quarkus:quarkus-jacoco")
    testImplementation("io.rest-assured:rest-assured")
    testImplementation("org.assertj:assertj-core:3.27.7")
}

configurations.all {
    resolutionStrategy.eachDependency {
        if (requested.group == "org.postgresql" && requested.name == "postgresql") {
            useVersion("42.7.15")
            because("42.7.14 has known vulnerabilities; remove when Quarkus ships 42.7.15 or newer")
        }
    }
}

group = "no.uyqn"
version = "1.0-SNAPSHOT"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(25)
    }
}

spotless {
    java {
        palantirJavaFormat("2.103.0")
        forbidWildcardImports()
        forbidModuleImports()
        shortenFullyQualifiedTypes()
    }
    kotlinGradle { ktlint() }
}

tasks.withType<JavaCompile> {
    options.encoding = "UTF-8"
    options.compilerArgs.add("-parameters")
}

tasks.withType<Test> {
    useJUnitPlatform()
}
