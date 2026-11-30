plugins {
    `java-library`
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(17)
    }
}

val primaSrc = rootProject.file("libs/prima-core-libs/java/PrimaDla/src")

sourceSets {
    main {
        java.setSrcDirs(listOf(primaSrc))
        // Keeps the *.xsd PAGE schemas on the runtime classpath.
        resources.setSrcDirs(listOf(primaSrc))
        resources.exclude("**/*.java")
    }
}

dependencies {
    api(project(":prima:PrimaBasic"))
    api(project(":prima:PrimaIo"))
    api(project(":prima:PrimaMaths"))
    // In Eclipse this was the "json-simple-tag" sibling project; the stock
    // json-simple artifact exposes the identical org.json.simple.* API.
    api(libs.json.simple)
}
