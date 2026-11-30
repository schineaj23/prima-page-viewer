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

val primaSrc = rootProject.file("libs/prima-core-libs/java/PrimaBasic/src")

sourceSets {
    main {
        // Point at the module's source tree instead of the default src/main/java...
        java.setSrcDirs(listOf(primaSrc))
        // ...and copy the same tree's non-Java files (e.g. *.gwt.xml) as resources.
        resources.setSrcDirs(listOf(primaSrc))
        resources.exclude("**/*.java")
    }
}
