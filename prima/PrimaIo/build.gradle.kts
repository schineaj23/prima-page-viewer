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

val primaSrc = rootProject.file("libs/prima-core-libs/java/PrimaIo/src")

sourceSets {
    main {
        java.setSrcDirs(listOf(primaSrc))
        resources.setSrcDirs(listOf(primaSrc))
        resources.exclude("**/*.java")
    }
}

dependencies {
    // `api` (not `implementation`) so consumers of PrimaIo also see PrimaBasic.
    api(project(":prima:PrimaBasic"))
}
