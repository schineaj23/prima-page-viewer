plugins {
    // `application` gives us `run` and `installDist`/`distZip` for a launchable app.
    application
}

repositories {
    mavenCentral()
}

java {
    toolchain {
        // SWT 3.130 requires Java 17+. The old 1.7-era sources compile fine under 17.
        languageVersion = JavaLanguageVersion.of(17)
    }
}

// --- SWT is published as a separate artifact per OS/CPU. Pick the right one. ---
val osName = System.getProperty("os.name").lowercase()
val osArch = System.getProperty("os.arch").lowercase()
val isMac = osName.contains("mac")

val swtPlatform = when {
    isMac && (osArch == "aarch64" || osArch == "arm64") -> "cocoa.macosx.aarch64"
    isMac                                               -> "cocoa.macosx.x86_64"
    osName.contains("win")                              -> "win32.win32.x86_64"
    osName.contains("linux") &&
        (osArch == "aarch64" || osArch == "arm64")      -> "gtk.linux.aarch64"
    osName.contains("linux")                            -> "gtk.linux.x86_64"
    else -> error("Unsupported OS/arch for SWT: $osName / $osArch")
}

dependencies {
    // PrimaDla transitively brings PrimaIo/PrimaBasic/PrimaMaths + json-simple (all `api`).
    implementation(project(":prima:PrimaDla"))

    implementation("org.eclipse.platform:org.eclipse.swt.$swtPlatform:${libs.versions.swt.get()}") {
        // SWT's POM declares a bogus ${osgi.platform} placeholder dependency; drop it.
        exclude(group = "org.eclipse.platform", module = "org.eclipse.swt.\${osgi.platform}")
    }
}

application {
    mainClass = "org.primaresearch.page.viewer.PageViewer"
    // On macOS, SWT's UI thread must be the first thread of the JVM.
    if (isMac) {
        applicationDefaultJvmArgs = listOf("-XstartOnFirstThread")
    }
}
